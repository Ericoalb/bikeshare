package br.ufal.ic.p2.bikeshare;

import br.ufal.ic.p2.bikeshare.core.Sistema;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class Facade {

    private final Sistema sistema = new Sistema();

    public String criarUsuario(String nome, String email, String senha, String tipo, String cpfOuCnpj)
            throws BikeshareException {
        return sistema.criarUsuario(nome, email, senha, tipo, cpfOuCnpj);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo,
                               String cnpj, String razaoSocial) throws BikeshareException {
        return sistema.criarUsuario(nome, email, senha, tipo, cnpj, razaoSocial);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo, String cpf,
                               String plano, String mensalidade) throws BikeshareException {
        return sistema.criarUsuario(nome, email, senha, tipo, cpf, plano, mensalidade);
    }

    public String criarUsuario(String nome, String email, String senha, String tipo, String cnpj,
                               String razaoSocial, String plano, String mensalidade)
            throws BikeshareException {
        return sistema.criarUsuario(nome, email, senha, tipo, cnpj, razaoSocial, plano, mensalidade);
    }

    public String getAtributoUsuario(String usuario, String atributo) throws BikeshareException {
        return sistema.getAtributoUsuario(usuario, atributo);
    }

    public String getUsuarioPorEmail(String email)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   EmailNaoPodeSerNuloException, UsuarioNaoExisteException {
        return sistema.getUsuarioPorEmail(email);
    }

    public void alterarUsuario(String usuario, String atributo, String valor) throws BikeshareException {
        sistema.alterarUsuario(usuario, atributo, valor);
    }

    public void alterarUsuario(String usuario, String atributo, String metodoPagamento, String chave)
            throws BikeshareException {
        sistema.alterarUsuario(usuario, atributo, metodoPagamento, chave);
    }

    public void alterarUsuario(String usuario, String atributo, String metodoPagamento,
                               String numero, String validade) throws BikeshareException {
        sistema.alterarUsuario(usuario, atributo, metodoPagamento, numero, validade);
    }

    public void removerUsuario(String usuario) throws BikeshareException {
        sistema.removerUsuario(usuario);
    }

    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        return sistema.criarEstacao(nome, endereco, capacidade);
    }

    public void adicionarBicicleta(String estacao, String bicicleta, String tipo)
            throws BikeshareException {
        sistema.adicionarBicicleta(estacao, bicicleta, tipo);
    }

    public void adicionarBicicleta(String estacao, String bicicleta, String tipo, String nivelBateria)
            throws BikeshareException {
        sistema.adicionarBicicleta(estacao, bicicleta, tipo, nivelBateria);
    }

    public void removerBicicleta(String estacao, String bicicleta) throws BikeshareException {
        sistema.removerBicicleta(estacao, bicicleta);
    }

    public String getAtributoBicicleta(String bicicleta, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException,
                   AtributoNaoExisteException, BicicletaNaoPossuiBateriaException {
        return sistema.getAtributoBicicleta(bicicleta, atributo);
    }

    public String getBicicletasDisponiveis(String estacao)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        return sistema.getBicicletasDisponiveis(estacao);
    }

    public String getVagasDisponiveis(String estacao)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        return sistema.getVagasDisponiveis(estacao);
    }

    public String getEstadoBicicleta(String bicicleta)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException {
        return sistema.getEstadoBicicleta(bicicleta);
    }

    public String retirarBicicleta(String usuario, String estacao, String bicicleta, String data)
            throws BikeshareException {
        return sistema.retirarBicicleta(usuario, estacao, bicicleta, data);
    }

    public void devolverBicicleta(String aluguel, String estacao, String data) throws BikeshareException {
        sistema.devolverBicicleta(aluguel, estacao, data);
    }

    public String getHistoricoAlugueis(String usuario)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        return sistema.getHistoricoAlugueis(usuario);
    }

    public String getHistoricoAlugueis(String usuario, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        return sistema.getHistoricoAlugueis(usuario, atributo);
    }

    public String getAtributoAluguel(String aluguel, String atributo)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   IdentificacaoAluguelNaoPodeSerNulaException, AluguelNaoExisteException,
                   AtributoNaoExisteException, AluguelAindaEstaEmAndamentoException {
        return sistema.getAtributoAluguel(aluguel, atributo);
    }

    public String criarPlano(String nome, String franquiaMinutos,
                             String valorMinutoExcedente, String mensalidade) throws BikeshareException {
        return sistema.criarPlano(nome, franquiaMinutos, valorMinutoExcedente, mensalidade);
    }

    public void lancaPenalidade(String usuario, String tipo, String valor, String motivo)
            throws BikeshareException {
        sistema.lancaPenalidade(usuario, tipo, valor, motivo);
    }

    public void lancaDefeito(String bicicleta, String descricao) throws BikeshareException {
        sistema.lancaDefeito(bicicleta, descricao);
    }

    public void concluiManutencao(String bicicleta) throws BikeshareException {
        sistema.concluiManutencao(bicicleta);
    }

    public String getTotalFaturado(String dataInicial, String dataFinal)
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   DataNaoPodeSerNulaException, DataInvalidaException,
                   DataFinalAnteriorADataInicialException {
        return sistema.getTotalFaturado(dataInicial, dataFinal);
    }

    public void undo()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   NaoHaComandoADesfazerException, ErroAoClonarEstadoException {
        sistema.undo();
    }

    public void redo()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   NaoHaComandoARefazerException, ErroAoClonarEstadoException {
        sistema.redo();
    }

    public void zerarSistema() throws BikeshareException {
        sistema.zerarSistema();
    }

    public void encerrarSistema()
            throws ErroAoCarregarSistemaException, ConfiguracaoInvalidaException,
                   ErroAoSalvarSistemaException {
        sistema.encerrarSistema();
    }
}
