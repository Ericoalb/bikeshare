package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nome;
    private String email;
    private String senha;
    private final String tipo;
    private String estado = "ativo";
    private String plano = "avulso";
    private Double mensalidade = null;
    private String aluguelAtivo = "nenhum";
    private double totalPendencias = 0.0;
    private List<Penalidade> penalidades = new ArrayList<>();
    private MetodoPagamento metodoPagamento = new MetodoPagamentoNenhum();
    private MetodoPagamentoSaldoPreCarregado carteiraPreCarregada = new MetodoPagamentoSaldoPreCarregado();

    public Usuario(String id, String nome, String email, String senha, String tipo,
                   String plano, Double mensalidade)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, NomeNaoPodeSerNuloException,
                   EmailNaoPodeSerNuloException, EmailInvalidoException, SenhaNaoPodeSerNulaException,
                   TipoInvalidoException, MensalidadeDeveSerNaoNegativaException {
        this.id = ValidadorTexto.exigirNaoNulo(id, IdentificacaoUsuarioNaoPodeSerNulaException::new);
        setNome(nome);
        setEmail(email);
        setSenha(senha);
        this.tipo = ValidadorTexto.exigirNaoNulo(tipo, TipoInvalidoException::new);
        if (mensalidade != null && (!Double.isFinite(mensalidade) || mensalidade < 0.0)) {
            throw new MensalidadeDeveSerNaoNegativaException();
        }
        this.plano = (plano == null || plano.trim().isEmpty()) ? "avulso" : plano;
        this.mensalidade = mensalidade;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public String getTipo() { return tipo; }
    public String getEstado() { return estado; }
    public String getPlano() { return plano; }
    public Double getMensalidade() { return mensalidade; }
    public String getMetodoPagamento() { return metodoPagamento.getTipo(); }
    public String getAluguelAtivo() { return aluguelAtivo; }
    public double getTotalPendencias() { return totalPendencias; }

    public void setNome(String nome) throws NomeNaoPodeSerNuloException {
        this.nome = ValidadorTexto.exigirNaoNulo(nome, NomeNaoPodeSerNuloException::new);
    }

    public void setEmail(String email) throws EmailNaoPodeSerNuloException, EmailInvalidoException {
        String limpo = ValidadorTexto.exigirNaoNulo(email, EmailNaoPodeSerNuloException::new);
        if (!limpo.contains("@")) {
            throw new EmailInvalidoException();
        }
        this.email = limpo;
    }

    public void setSenha(String senha) throws SenhaNaoPodeSerNulaException {
        ValidadorTexto.exigirNaoNulo(senha, SenhaNaoPodeSerNulaException::new);
        this.senha = senha;
    }

    public List<Penalidade> getPenalidades() {
        if (penalidades == null) {
            penalidades = new ArrayList<>();
        }
        return Collections.unmodifiableList(penalidades);
    }

    public void aplicarPlanoAvulso() {
        this.plano = "avulso";
        this.mensalidade = null;
    }

    public void aplicarPlanoAssinantePadrao(ConfiguracaoSistema config) {
        if (!"assinante".equals(this.plano)) {
            this.plano = "assinante";
            this.mensalidade = config.getMensalidadeAssinantePadrao();
        }
    }

    public void aplicarPlanoCustomizado(Plano planoCustom) throws PlanoInvalidoException {
        if (planoCustom == null) {
            throw new PlanoInvalidoException();
        }
        this.plano = planoCustom.getNome();
        this.mensalidade = planoCustom.getMensalidade();
    }

    public void configurarSaldoPreCarregado() {
        this.metodoPagamento = carteiraPreCarregada;
    }

    public void configurarPix(String chavePix) throws ChavePixNaoPodeSerNulaException {
        this.metodoPagamento = new MetodoPagamentoPix(chavePix);
    }

    public void configurarCartao(String numeroCartao, String validadeCartao)
            throws NumeroDoCartaoNaoPodeSerNuloException, NumeroDoCartaoInvalidoException,
                   ValidadeDoCartaoNaoPodeSerNulaException, ValidadeDoCartaoInvalidaException {
        this.metodoPagamento = new MetodoPagamentoCartao(numeroCartao, validadeCartao);
    }

    public void adicionarSaldo(double valor)
            throws UsuarioNaoUsaSaldoPreCarregadoException, ValorDeveSerPositivoException {
        metodoPagamento.adicionarSaldo(valor);
    }

    public void adicionarPenalidade(Penalidade penalidade) throws MotivoNaoPodeSerNuloException {
        if (penalidade == null) {
            throw new MotivoNaoPodeSerNuloException();
        }
        if (penalidades == null) {
            penalidades = new ArrayList<>();
        }
        penalidades.add(penalidade);
        this.totalPendencias += penalidade.getValor();
        this.estado = "inadimplente";
    }

    public void validarAptoParaAluguel()
            throws UsuarioInadimplenteException, UsuarioJaPossuiUmAluguelEmAndamentoException {
        if ("inadimplente".equals(estado)) {
            throw new UsuarioInadimplenteException();
        }
        if (!"nenhum".equals(aluguelAtivo)) {
            throw new UsuarioJaPossuiUmAluguelEmAndamentoException();
        }
    }

    public void validarMetodoPagamentoParaRetirada()
            throws MetodoDePagamentoNaoCadastradoException, SaldoInsuficienteException {
        metodoPagamento.validarParaRetirada();
    }

    public void debitarParaAluguel(double valor) throws SaldoInsuficienteException {
        metodoPagamento.debitar(valor);
    }

    public void iniciarAluguel(String aluguelId) throws IdentificacaoAluguelNaoPodeSerNulaException {
        this.aluguelAtivo = ValidadorTexto.exigirNaoNulo(
                aluguelId, IdentificacaoAluguelNaoPodeSerNulaException::new);
    }

    public void finalizarAluguel() {
        this.aluguelAtivo = "nenhum";
    }

    public String getAtributo(String atributo)
            throws AtributoNaoExisteException, PlanoNaoPossuiMensalidadeException,
                   UsuarioNaoUsaCartaoException, UsuarioNaoUsaPixException,
                   UsuarioNaoUsaSaldoPreCarregadoException, UsuarioNaoEhPessoaFisicaException,
                   UsuarioNaoEhPessoaJuridicaException {
        if (atributo == null || atributo.trim().isEmpty()) {
            throw new AtributoNaoExisteException();
        }
        String basico = obterAtributoBasico(atributo);
        if (basico != null) return basico;
        String pagamento = obterAtributoPagamento(atributo);
        if (pagamento != null) return pagamento;
        if ("mensalidade".equals(atributo)) return obterMensalidadeFormatada();
        return getAtributoEspecifico(atributo);
    }

    private String obterAtributoBasico(String atributo) {
        switch (atributo) {
            case "nome": return getNome();
            case "email": return getEmail();
            case "senha": return getSenha();
            case "tipo": return getTipo();
            case "estado": return getEstado();
            case "plano": return getPlano();
            case "metodoPagamento": return getMetodoPagamento();
            case "aluguelAtivo": return getAluguelAtivo();
            case "totalPendencias": return String.format(Locale.GERMAN, "%.2f", totalPendencias);
            default: return null;
        }
    }

    private String obterAtributoPagamento(String atributo)
            throws UsuarioNaoUsaCartaoException, UsuarioNaoUsaPixException,
                   UsuarioNaoUsaSaldoPreCarregadoException {
        switch (atributo) {
            case "numeroCartao": return metodoPagamento.getNumeroCartao();
            case "validadeCartao": return metodoPagamento.getValidadeCartao();
            case "chavePix": return metodoPagamento.getChavePix();
            case "saldo": return metodoPagamento.getSaldoFormatado();
            default: return null;
        }
    }

    private String obterMensalidadeFormatada() throws PlanoNaoPossuiMensalidadeException {
        if ("avulso".equals(plano) || mensalidade == null) {
            throw new PlanoNaoPossuiMensalidadeException();
        }
        return String.format(Locale.GERMAN, "%.2f", mensalidade);
    }

    protected abstract String getAtributoEspecifico(String atributo)
            throws AtributoNaoExisteException, UsuarioNaoEhPessoaFisicaException,
                   UsuarioNaoEhPessoaJuridicaException;
}
