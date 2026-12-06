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

    private final Supplier<RepositorioSistema> repoSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;
    private final PlanoService planoService;

    public UsuarioService(Supplier<RepositorioSistema> repoSupplier,
                          Supplier<ConfiguracaoSistema> configSupplier,
                          PlanoService planoService) {
        this.repoSupplier = repoSupplier;
        this.configSupplier = configSupplier;
        this.planoService = planoService;
    }

    public Usuario buscarUsuario(String usuarioId)
            throws UsuarioIdNulaException, UsuarioNaoExisteException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                usuarioId, UsuarioIdNulaException::new);
        Usuario usuario = repoSupplier.get().buscarUsuarioPorId(idLimpo);
        if (usuario == null) {
            throw new UsuarioNaoExisteException();
        }
        return usuario;
    }

    public String criarPessoaFisica(String nome, String email, String senha, String tipo,
                                           String cpf, String plano, String mensalidade, boolean exigirPlano)
            throws BikeshareException {
        RepositorioSistema repo = repoSupplier.get();
        String[] base = validarDadosComuns(nome, email, senha, tipo, "pessoaFisica", repo);
        String cpfLimpo = ValidadorUsuario.validarCpf(cpf);
        String planoFinal = exigirPlano ? plano.trim() : "avulso";
        Double valorMensalidade = exigirPlano
                ? ValidadorUsuario.validarPlanoEMensalidade(plano, mensalidade) : null;
        String id = repo.gerarProximoIdUsuario();
        repo.registrarUsuario(new UsuarioPessoaFisica(
                id, base[0], base[1], base[2], cpfLimpo, planoFinal, valorMensalidade));
        return id;
    }

    public String criarPessoaJuridica(String nome, String email, String senha, String tipo,
                                             String cnpj, String razaoSocial,
                                             String plano, String mensalidade, boolean exigirPlano)
            throws BikeshareException {
        RepositorioSistema repo = repoSupplier.get();
        String[] base = validarDadosComuns(nome, email, senha, tipo, "pessoaJuridica", repo);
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

    private String[] validarDadosComuns(String nome, String email, String senha, String tipo,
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
            throws UsuarioIdNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException, PlanoSemMensalidadeException,
                   UsuarioNaoUsaCartaoException, UsuarioNaoUsaPixException,
                   UsuarioSemSaldoException, UsuarioNaoPFException,
                   UsuarioNaoPJException {
        return buscarUsuario(usuarioId).getAtributo(atributo);
    }

    public String getUsuarioPorEmail(String email)
            throws EmailNaoPodeSerNuloException, UsuarioNaoExisteException {
        String emailBuscado = ValidadorTexto.exigirNaoNulo(email, EmailNaoPodeSerNuloException::new);
        for (Usuario usuario : repoSupplier.get().listarUsuarios()) {
            if (usuario.getEmail().equalsIgnoreCase(emailBuscado)) {
                return usuario.getId();
            }
        }
        throw new UsuarioNaoExisteException();
    }

    public void alterarUsuario(String usuarioId, String atributo, String valor) throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        String atributoLimpo = ValidadorTexto.exigirNaoNulo(
                atributo, AtributoImutavelException::new);
        aplicarAlteracao(usuario, atributoLimpo, valor);
    }

    private void aplicarAlteracao(Usuario usuario, String atributo, String valor)
            throws BikeshareException {
        switch (atributo) {
            case "nome": usuario.setNome(ValidadorUsuario.validarNome(valor)); break;
            case "email":
                usuario.setEmail(ValidadorUsuario.validarEmail(
                        valor, repoSupplier.get().listarUsuarios(), usuario.getId()));
                break;
            case "senha": usuario.setSenha(ValidadorUsuario.validarSenha(valor)); break;
            case "plano": alterarPlano(usuario, valor); break;
            case "metodoPagamento": ativarSaldo(usuario, valor); break;
            case "saldo": recarregarSaldo(usuario, valor); break;
            default: throw new AtributoImutavelException();
        }
    }

    private void ativarSaldo(Usuario usuario, String valor)
            throws MetodoPagamentoInvalidoException {
        if (valor == null || !"saldoPreCarregado".equals(valor.trim())) {
            throw new MetodoPagamentoInvalidoException();
        }
        usuario.usarSaldo();
    }

    private void recarregarSaldo(Usuario usuario, String valor) throws BikeshareException {
        if (!"saldoPreCarregado".equals(usuario.getMetodoPagamento())) {
            throw new UsuarioSemSaldoException();
        }
        double recarga = ValidadorNumerico.lerValorMonetario(
                valor, ValorNaoPodeSerNuloException::new,
                ValorDeveSerNumericoException::new, ValorDeveSerPositivoException::new);
        usuario.adicionarSaldo(recarga);
    }

    private void alterarPlano(Usuario usuario, String valor) throws PlanoInvalidoException {
        String planoNome = ValidadorTexto.exigirNaoNulo(valor, PlanoInvalidoException::new);
        if ("avulso".equals(planoNome)) {
            usuario.aplicarPlanoAvulso();
        } else if ("assinante".equals(planoNome)) {
            usuario.aplicarAssinantePadrao(configSupplier.get());
        } else {
            usuario.aplicarPlanoCustom(planoService.buscarPlanoCustom(planoNome));
        }
    }

    public void alterarUsuarioPix(String usuarioId, String atributo, String metodoPagamento, String chave)
            throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        validarMetodoHeader(atributo, metodoPagamento, "pix");
        usuario.configurarPix(chave);
    }

    public void alterarUsuarioCartao(String usuarioId, String atributo, String metodoPagamento,
                                     String numero, String validade) throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        validarMetodoHeader(atributo, metodoPagamento, "cartao");
        usuario.configurarCartao(numero, validade);
    }

    private void validarMetodoHeader(String atributo, String informado, String esperado)
            throws AtributoImutavelException, MetodoPagamentoInvalidoException {
        if (!"metodoPagamento".equals(atributo)) {
            throw new AtributoImutavelException();
        }
        if (!esperado.equals(informado)) {
            throw new MetodoPagamentoInvalidoException();
        }
    }

    public void removerUsuario(String usuarioId)
            throws UsuarioIdNulaException, UsuarioNaoExisteException,
                   UsuarioComAluguelAtivoException {
        Usuario usuario = buscarUsuario(usuarioId);
        if (!"nenhum".equals(usuario.getAluguelAtivo())) {
            throw new UsuarioComAluguelAtivoException();
        }
        repoSupplier.get().removerUsuarioPorId(usuario.getId());
    }

    public void lancaPenalidade(String usuarioId, String tipo, String valorStr, String motivo)
            throws BikeshareException {
        Usuario usuario = buscarUsuario(usuarioId);
        if (tipo == null || (!"dano".equals(tipo.trim()) && !"usoIndevido".equals(tipo.trim()))) {
            throw new TipoPenalidadeInvalidoException();
        }
        double valor = ValidadorNumerico.lerValorMonetario(
                valorStr, ValorNaoPodeSerNuloException::new,
                ValorDeveSerNumericoException::new, ValorDeveSerPositivoException::new);
        String motivoLimpo = ValidadorTexto.exigirNaoNulo(motivo, MotivoNaoPodeSerNuloException::new);
        Penalidade penalidade = "dano".equals(tipo.trim())
                ? new PenalidadeDano(valor, motivoLimpo)
                : new PenalidadeUsoIndevido(valor, motivoLimpo);
        usuario.adicionarPenalidade(penalidade);
    }
}
