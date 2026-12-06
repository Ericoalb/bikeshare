package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;

public abstract class Bicicleta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String tipo;
    private String estado = "disponivel";
    private String estacaoId;

    public Bicicleta(String id, String tipo, String estacaoId)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, TipoInvalidoException,
                   IdentificacaoEstacaoNaoPodeSerNulaException {
        this.id = ValidadorTexto.exigirNaoNulo(id, IdentificacaoBicicletaNaoPodeSerNulaException::new);
        this.tipo = ValidadorTexto.exigirNaoNulo(tipo, TipoInvalidoException::new);
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public String getEstado() { return estado; }
    public String getEstacaoId() { return estacaoId; }

    public abstract boolean isDisponivelParaUso(ConfiguracaoSistema config);

    public abstract double calcularTarifaAdicional(long minutos, ConfiguracaoSistema config);

    public void validarDisponibilidadeParaRetirada(ConfiguracaoSistema config)
            throws BicicletaNaoEstaDisponivelException, NivelDeBateriaInsuficienteException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaNaoEstaDisponivelException();
        }
    }

    public void validarRemocao() throws BicicletaNaoEstaDisponivelException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaNaoEstaDisponivelException();
        }
    }

    public void marcarEmUso() throws BicicletaNaoEstaDisponivelException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaNaoEstaDisponivelException();
        }
        this.estado = "emUso";
        this.estacaoId = "nenhuma";
    }

    public void devolverParaEstacao(String estacaoDestinoId)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, AluguelNaoEstaEmAndamentoException {
        if (!"emUso".equals(estado)) {
            throw new AluguelNaoEstaEmAndamentoException();
        }
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoDestinoId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
        this.estado = "disponivel";
    }

    public void enviarParaManutencao(String estacaoDestinoId)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, AluguelNaoEstaEmAndamentoException {
        if (!"emUso".equals(estado)) {
            throw new AluguelNaoEstaEmAndamentoException();
        }
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoDestinoId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
        this.estado = "emManutencao";
    }

    public void lancarDefeito()
            throws NaoEPossivelLancarDefeitoEmBicicletaEmUsoException, BicicletaJaEstaEmManutencaoException {
        if ("emUso".equals(estado)) {
            throw new NaoEPossivelLancarDefeitoEmBicicletaEmUsoException();
        }
        if ("emManutencao".equals(estado)) {
            throw new BicicletaJaEstaEmManutencaoException();
        }
        this.estado = "emManutencao";
    }

    public void concluirManutencao() throws BicicletaNaoEstaEmManutencaoException {
        if (!"emManutencao".equals(estado)) {
            throw new BicicletaNaoEstaEmManutencaoException();
        }
        this.estado = "disponivel";
    }

    public String getAtributo(String atributo)
            throws AtributoNaoExisteException, BicicletaNaoPossuiBateriaException {
        if (atributo == null || atributo.trim().isEmpty()) {
            throw new AtributoNaoExisteException();
        }
        switch (atributo) {
            case "tipo":
                return getTipo();
            case "estado":
                return getEstado();
            case "estacao":
                return getEstacaoId();
            default:
                return getAtributoEspecifico(atributo);
        }
    }

    protected abstract String getAtributoEspecifico(String atributo)
            throws AtributoNaoExisteException, BicicletaNaoPossuiBateriaException;
}
