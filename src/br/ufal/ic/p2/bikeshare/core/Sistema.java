package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.persistence.PersistenciaSistema;
import br.ufal.ic.p2.bikeshare.services.*;
import java.io.*;

public class Sistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private RepositorioSistema repositorio;
    private transient boolean estadoCarregado;
    private transient ConfiguracaoSistema configuracao;
    private transient ControleTransacional controleTransacional;
    private transient PlanoService planoService;
    private transient UsuarioService usuarioService;
    private transient EstacaoService estacaoService;
    private transient AluguelService aluguelService;

    @FunctionalInterface
    public interface ComandoSemRetorno {
        void executar() throws BikeshareException;
    }

    private void garantirInicializacaoComponentes() throws ConfiguracaoInvalidaException {
        if (configuracao == null) {
            configuracao = ConfiguracaoSistema.carregar();
        }
        if (controleTransacional == null) controleTransacional = new ControleTransacional();
        if (planoService == null) planoService = new PlanoService(() -> repositorio, () -> configuracao);
        if (usuarioService == null) {
            usuarioService = new UsuarioService(() -> repositorio, () -> configuracao, planoService);
        }
        if (estacaoService == null) estacaoService = new EstacaoService(() -> repositorio, () -> configuracao);
        if (aluguelService == null) {
            aluguelService = new AluguelService(
                    () -> repositorio, () -> configuracao, usuarioService, estacaoService, planoService);
        }
    }

    private void garantirEstadoCarregado()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException {
        if (!estadoCarregado) {
            repositorio = PersistenciaSistema.carregar();
            estadoCarregado = true;
        }
        if (repositorio == null) {
            repositorio = new RepositorioSistema();
        }
        repositorio.garantirInicializacao();
        garantirInicializacaoComponentes();
    }

    private byte[] clonarEstado() throws ErroAoClonarEstadoException {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(repositorio);
            oos.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new ErroAoClonarEstadoException("Erro ao clonar estado: " + e.getMessage(), e);
        }
    }

    private void restaurarEstado(byte[] bytes) throws ErroAoClonarEstadoException {
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            ObjectInputStream ois = new ObjectInputStream(bais);
            RepositorioSistema restaurado = (RepositorioSistema) ois.readObject();
            restaurado.garantirInicializacao();
            this.repositorio = restaurado;
        } catch (IOException | ClassNotFoundException e) {
            throw new ErroAoClonarEstadoException("Erro ao restaurar estado: " + e.getMessage(), e);
        }
    }

    private synchronized <T> T executarComando(OperacaoTransacional<T> comando) throws BikeshareException {
        garantirEstadoCarregado();
        return controleTransacional.executar(comando, this::clonarEstado, this::restaurarEstado);
    }

    private synchronized void executarSemRetorno(ComandoSemRetorno comando) throws BikeshareException {
        executarComando(() -> {
            comando.executar();
            return null;
        });
    }

    public synchronized void undo()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   NaoHaComandoADesfazerException, ErroAoClonarEstadoException {
        garantirEstadoCarregado();
        controleTransacional.undo(this::clonarEstado, this::restaurarEstado);
    }

    public synchronized void redo()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   NaoHaComandoARefazerException, ErroAoClonarEstadoException {
        garantirEstadoCarregado();
        controleTransacional.redo(this::clonarEstado, this::restaurarEstado);
    }

    public synchronized void zerarSistema() throws BikeshareException {
        executarSemRetorno(() -> repositorio.zerar());
    }

    public synchronized void encerrarSistema()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException, ErroAoSalvarSistemaException {
        garantirEstadoCarregado();
        PersistenciaSistema.salvar(repositorio);
    }

    public synchronized String criarUsuario(String nome, String email, String senha, String tipo, String cpf)
            throws BikeshareException {
        return executarComando(() -> usuarioService.criarUsuarioPessoaFisica(
                nome, email, senha, tipo, cpf, null, null, false));
    }

    public synchronized String criarUsuario(String nome, String email, String senha, String tipo,
                                            String cnpj, String razaoSocial) throws BikeshareException {
        return executarComando(() -> usuarioService.criarUsuarioPessoaJuridica(
                nome, email, senha, tipo, cnpj, razaoSocial, null, null, false));
    }

    public synchronized String criarUsuario(String nome, String email, String senha, String tipo, String cpf,
                                            String plano, String mensalidade) throws BikeshareException {
        return executarComando(() -> usuarioService.criarUsuarioPessoaFisica(
                nome, email, senha, tipo, cpf, plano, mensalidade, true));
    }

    public synchronized String criarUsuario(String nome, String email, String senha, String tipo, String cnpj,
                                            String razaoSocial, String plano, String mensalidade)
            throws BikeshareException {
        return executarComando(() -> usuarioService.criarUsuarioPessoaJuridica(
                nome, email, senha, tipo, cnpj, razaoSocial, plano, mensalidade, true));
    }

    public synchronized String getAtributoUsuario(String usuarioId, String atributo) throws BikeshareException {
        garantirEstadoCarregado();
        return usuarioService.getAtributoUsuario(usuarioId, atributo);
    }

    public synchronized String getUsuarioPorEmail(String email)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   EmailNaoPodeSerNuloException, UsuarioNaoExisteException {
        garantirEstadoCarregado();
        return usuarioService.getUsuarioPorEmail(email);
    }

    public synchronized void alterarUsuario(String usuarioId, String atributo, String valor)
            throws BikeshareException {
        executarSemRetorno(() -> usuarioService.alterarUsuario(usuarioId, atributo, valor));
    }

    public synchronized void alterarUsuario(String usuarioId, String atributo, String metodo, String chave)
            throws BikeshareException {
        executarSemRetorno(() -> usuarioService.alterarUsuarioPix(usuarioId, atributo, metodo, chave));
    }

    public synchronized void alterarUsuario(String usuarioId, String atributo, String metodo,
                                            String numero, String validade) throws BikeshareException {
        executarSemRetorno(() -> usuarioService.alterarUsuarioCartao(
                usuarioId, atributo, metodo, numero, validade));
    }

    public synchronized void removerUsuario(String usuarioId) throws BikeshareException {
        executarSemRetorno(() -> usuarioService.removerUsuario(usuarioId));
    }

    public synchronized String criarEstacao(String nome, String endereco, String capacidade)
            throws BikeshareException {
        return executarComando(() -> estacaoService.criarEstacao(nome, endereco, capacidade));
    }

    public synchronized String getVagasDisponiveis(String estacaoId)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        garantirEstadoCarregado();
        return estacaoService.getVagasDisponiveis(estacaoId);
    }

    public synchronized String getBicicletasDisponiveis(String estacaoId)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        garantirEstadoCarregado();
        return estacaoService.getBicicletasDisponiveis(estacaoId);
    }

    public synchronized void adicionarBicicleta(String estacaoId, String bicicletaId, String tipo)
            throws BikeshareException {
        executarSemRetorno(() -> estacaoService.adicionarBicicletaConvencional(estacaoId, bicicletaId, tipo));
    }

    public synchronized void adicionarBicicleta(String estacaoId, String bicicletaId, String tipo,
                                                String nivelBateria) throws BikeshareException {
        executarSemRetorno(() -> estacaoService.adicionarBicicletaEletrica(
                estacaoId, bicicletaId, tipo, nivelBateria));
    }

    public synchronized void removerBicicleta(String estacaoId, String bicicletaId) throws BikeshareException {
        executarSemRetorno(() -> estacaoService.removerBicicleta(estacaoId, bicicletaId));
    }

    public synchronized String getAtributoBicicleta(String bicicletaId, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException,
                   AtributoNaoExisteException, BicicletaNaoPossuiBateriaException {
        garantirEstadoCarregado();
        return estacaoService.getAtributoBicicleta(bicicletaId, atributo);
    }

    public synchronized String getEstadoBicicleta(String bicicletaId)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException {
        garantirEstadoCarregado();
        return estacaoService.getEstadoBicicleta(bicicletaId);
    }

    public synchronized String retirarBicicleta(String usuarioId, String estacaoId,
                                                String bicicletaId, String dataStr) throws BikeshareException {
        return executarComando(() -> aluguelService.retirarBicicleta(
                usuarioId, estacaoId, bicicletaId, dataStr));
    }

    public synchronized void devolverBicicleta(String aluguelId, String estacaoId, String dataStr)
            throws BikeshareException {
        executarSemRetorno(() -> aluguelService.devolverBicicleta(aluguelId, estacaoId, dataStr));
    }

    public synchronized String getAtributoAluguel(String aluguelId, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoAluguelNaoPodeSerNulaException, AluguelNaoExisteException,
                   AtributoNaoExisteException, AluguelAindaEstaEmAndamentoException {
        garantirEstadoCarregado();
        return aluguelService.getAtributoAluguel(aluguelId, atributo);
    }

    public synchronized String getHistoricoAlugueis(String usuarioId)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        garantirEstadoCarregado();
        return aluguelService.getHistoricoAlugueis(usuarioId);
    }

    public synchronized String getHistoricoAlugueis(String usuarioId, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        garantirEstadoCarregado();
        return aluguelService.getHistoricoAlugueis(usuarioId, atributo);
    }

    public synchronized String criarPlano(String nome, String franquiaMinutos,
                                          String valorMinutoExcedente, String mensalidade)
            throws BikeshareException {
        return executarComando(() -> planoService.criarPlano(
                nome, franquiaMinutos, valorMinutoExcedente, mensalidade));
    }

    public synchronized void lancaPenalidade(String usuarioId, String tipo, String valorStr, String motivo)
            throws BikeshareException {
        executarSemRetorno(() -> usuarioService.lancaPenalidade(usuarioId, tipo, valorStr, motivo));
    }

    public synchronized void lancaDefeito(String bicicletaId, String descricao) throws BikeshareException {
        executarSemRetorno(() -> estacaoService.lancaDefeito(bicicletaId, descricao));
    }

    public synchronized void concluiManutencao(String bicicletaId) throws BikeshareException {
        executarSemRetorno(() -> estacaoService.concluiManutencao(bicicletaId));
    }

    public synchronized String getTotalFaturado(String dataInicial, String dataFinal)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   DataNaoPodeSerNulaException, DataInvalidaException,
                   DataFinalAnteriorADataInicialException {
        garantirEstadoCarregado();
        return aluguelService.getTotalFaturado(dataInicial, dataFinal);
    }
}
