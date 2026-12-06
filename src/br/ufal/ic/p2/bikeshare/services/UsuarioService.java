package br.ufal.ic.p2.bikeshare.services;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.RepositorioSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorNumerico;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.core.ValidadorUsuario;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.*;
import java.util.function.Supplier;

public class UsuarioService {

    private final Supplier<RepositorioSistema> repositorioSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;
    private final PlanoService planoService;

    public UsuarioService(Supplier<RepositorioSistema> repositorioSupplier,
                          Supplier<ConfiguracaoSistema> configSupplier,
                          PlanoService planoService) {
        this.repositorioSupplier = repositorioSupplier;
        this.configSupplier = configSupplier;
        this.planoService = planoService;
    }

    public Usuario buscarUsuario(String usuarioId)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                usuarioId, IdentificacaoUsuarioNaoPodeSerNulaException::new);
        Usuario usuario = repositorioSupplier.get().buscarUsuarioPorId(idLimpo);
        if (usuario == null) {
            throw new UsuarioNaoExisteException();
        }
        return usuario;
    }

    public String criarUsuarioPessoaFisica(String nome, String email, String senha, String tipo,
                                           String cpf, String plano, String mensalidade, boolean exigirPlano)
            throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        String[] base = validarDadosBasicosCriacao(nome, email, senha, tipo, "pessoaFisica", repo);
        String cpfLimpo = ValidadorUsuario.validarCpf(cpf);
        String planoFinal = exigirPlano ? plano.trim() : "avulso";
        Double valorMensalidade = exigirPlano
                ? ValidadorUsuario.validarPlanoEMensalidade(plano, mensalidade) : null;
        String id = repo.gerarProximoIdUsuario();
        repo.registrarUsuario(new UsuarioPessoaFisica(
                id, base[0], base[1], base[2], cpfLimpo, planoFinal, valorMensalidade));
        return id;
    }

    public String criarUsuarioPessoaJuridica(String nome, String email, String senha, String tipo,
                                             String cnpj, String razaoSocial,
                                             String plano, String mensalidade, boolean exigirPlano)
            throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        String[] base = validarDadosBasicosCriacao(nome, email, senha, tipo, "pessoaJuridica", repo);
        String cnpjLimpo = ValidadorUsuario.validarCnpj(cnpj);
        String razaoLimpa = ValidadorUsuario.validarRazaoSocial(razaoSocial);
        String planoFinal = exigirPlano ? plano.trim() : "avulso";
        Double valorMensalidade = exigirPlano
                ? ValidadorUsuario.validarPlanoEMensalidade(plano, mensalidade) : null;
        String id = repo.gerarProximoIdUsuario();
        repo.registrarUsuario(new UsuarioPessoaJuridica(
                id, base[0], base[1], base[2], cnpjLimpo, razaoLimpa, planoFinal, valorMensalidade));
        return id;
    }

    private String[] validarDadosBasicosCriacao(String nome, String email, String senha, String tipo,
                                                 String tipoEsperado, RepositorioSistema repo)
            throws NomeNaoPodeSerNuloException, EmailNaoPodeSerNuloException, EmailInvalidoException,
                   EmailJaCadastradoException, SenhaNaoPodeSerNulaException, TipoInvalidoException {
        String nomeLimpo = ValidadorUsuario.validarNome(nome);
        String emailLimpo = ValidadorUsuario.validarEmail(email, repo.listarUsuarios(), null);
        String senhaValida = ValidadorUsuario.validarSenha(senha);
        ValidadorUsuario.validarTipoEsperado(tipo, tipoEsperado);
        return new String[] { nomeLimpo, emailLimpo, senhaValida };
    }

    public String getAtributoUsuario(String usuarioId, String atributo)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException, PlanoNaoPossuiMensalidadeException,
                   UsuarioNaoUsaCartaoException, UsuarioNaoUsaPixException,
                   UsuarioNaoUsaSaldoPreCarregadoException, UsuarioNaoEhPessoaFisicaException,
                   UsuarioNaoEhPessoaJuridicaException {
        return buscarUsuario(usuarioId).getAtributo(atributo);
    }

    public String getUsuarioPorEmail(String email)
            throws EmailNaoPodeSerNuloException, UsuarioNaoExisteException {
        String emailBuscado = ValidadorTexto.exigirNaoNulo(email, EmailNaoPodeSerNuloException::new);
        for (Usuario usuario : repositorioSupplier.get().listarUsuarios()) {
            if (usuario.getEmail().equalsIgnoreCase(emailBuscado)) {
                return usuario.getId();
            }
        }
        throw new UsuarioNaoExisteException();
    }

    public void alterarUsuario(String usuarioId, String atributo, String valor) throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        String atributoLimpo = ValidadorTexto.exigirNaoNulo(
                atributo, AtributoNaoPodeSerAlteradoException::new);
        aplicarAlteracaoAtributo(usuario, atributoLimpo, valor);
    }

    private void aplicarAlteracaoAtributo(Usuario usuario, String atributo, String valor)
            throws BikeshareException {
        switch (atributo) {
            case "nome": usuario.setNome(ValidadorUsuario.validarNome(valor)); break;
            case "email":
                usuario.setEmail(ValidadorUsuario.validarEmail(
                        valor, repositorioSupplier.get().listarUsuarios(), usuario.getId()));
                break;
            case "senha": usuario.setSenha(ValidadorUsuario.validarSenha(valor)); break;
            case "plano": alterarPlanoUsuario(usuario, valor); break;
            case "metodoPagamento": aplicarSaldoPreCarregado(usuario, valor); break;
            case "saldo": recarregarSaldoUsuario(usuario, valor); break;
            default: throw new AtributoNaoPodeSerAlteradoException();
        }
    }

    private void aplicarSaldoPreCarregado(Usuario usuario, String valor)
            throws ValorDeMetodoDePagamentoInvalidoException {
        if (valor == null || !"saldoPreCarregado".equals(valor.trim())) {
            throw new ValorDeMetodoDePagamentoInvalidoException();
        }
        usuario.configurarSaldoPreCarregado();
    }

    private void recarregarSaldoUsuario(Usuario usuario, String valor) throws BikeshareException {
        if (!"saldoPreCarregado".equals(usuario.getMetodoPagamento())) {
            throw new UsuarioNaoUsaSaldoPreCarregadoException();
        }
        double recarga = ValidadorNumerico.converterValorMonetarioPositivo(
                valor, ValorNaoPodeSerNuloException::new,
                ValorDeveSerNumericoException::new, ValorDeveSerPositivoException::new);
        usuario.adicionarSaldo(recarga);
    }

    private void alterarPlanoUsuario(Usuario usuario, String valor) throws PlanoInvalidoException {
        String planoNome = ValidadorTexto.exigirNaoNulo(valor, PlanoInvalidoException::new);
        if ("avulso".equals(planoNome)) {
            usuario.aplicarPlanoAvulso();
        } else if ("assinante".equals(planoNome)) {
            usuario.aplicarPlanoAssinantePadrao(configSupplier.get());
        } else {
            usuario.aplicarPlanoCustomizado(planoService.buscarPlanoCustomizado(planoNome));
        }
    }

    public void alterarUsuarioPix(String usuarioId, String atributo, String metodoPagamento, String chave)
            throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        validarCabecalhoMetodoPagamento(atributo, metodoPagamento, "pix");
        usuario.configurarPix(chave);
    }

    public void alterarUsuarioCartao(String usuarioId, String atributo, String metodoPagamento,
                                     String numero, String validade) throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        validarCabecalhoMetodoPagamento(atributo, metodoPagamento, "cartao");
        usuario.configurarCartao(numero, validade);
    }

    private void validarCabecalhoMetodoPagamento(String atributo, String informado, String esperado)
            throws AtributoNaoPodeSerAlteradoException, ValorDeMetodoDePagamentoInvalidoException {
        if (!"metodoPagamento".equals(atributo)) {
            throw new AtributoNaoPodeSerAlteradoException();
        }
        if (!esperado.equals(informado)) {
            throw new ValorDeMetodoDePagamentoInvalidoException();
        }
    }

    public void removerUsuario(String usuarioId)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   NaoEPossivelRemoverUsuarioComAluguelEmAndamentoException {
        Usuario usuario = buscarUsuario(usuarioId);
        if (!"nenhum".equals(usuario.getAluguelAtivo())) {
            throw new NaoEPossivelRemoverUsuarioComAluguelEmAndamentoException();
        }
        repositorioSupplier.get().removerUsuarioPorId(usuario.getId());
    }

    public void lancaPenalidade(String usuarioId, String tipo, String valorStr, String motivo)
            throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        if (tipo == null || (!"dano".equals(tipo.trim()) && !"usoIndevido".equals(tipo.trim()))) {
            throw new TipoDePenalidadeInvalidoException();
        }
        double valor = ValidadorNumerico.converterValorMonetarioPositivo(
                valorStr, ValorNaoPodeSerNuloException::new,
                ValorDeveSerNumericoException::new, ValorDeveSerPositivoException::new);
        String motivoLimpo = ValidadorTexto.exigirNaoNulo(motivo, MotivoNaoPodeSerNuloException::new);
        Penalidade penalidade = "dano".equals(tipo.trim())
                ? new PenalidadeDano(valor, motivoLimpo)
                : new PenalidadeUsoIndevido(valor, motivoLimpo);
        usuario.adicionarPenalidade(penalidade);
    }
}
