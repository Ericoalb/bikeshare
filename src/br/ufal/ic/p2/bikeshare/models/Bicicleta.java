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
            throws BicicletaIdNulaException, TipoInvalidoException,
                   EstacaoIdNulaException {
        this.id = ValidadorTexto.exigirNaoNulo(id, BicicletaIdNulaException::new);
        this.tipo = ValidadorTexto.exigirNaoNulo(tipo, TipoInvalidoException::new);
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoId, EstacaoIdNulaException::new);
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public String getEstado() { return estado; }
    public String getEstacaoId() { return estacaoId; }

    public abstract boolean isDisponivelParaUso(ConfiguracaoSistema config);

    public abstract double calcularAdicional(long minutos, ConfiguracaoSistema config);

    public void validarRetirada(ConfiguracaoSistema config)
            throws BicicletaIndisponivelException, BateriaInsuficienteException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaIndisponivelException();
        }
    }

    public void validarRemocao() throws BicicletaIndisponivelException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaIndisponivelException();
        }
    }

    public void marcarEmUso() throws BicicletaIndisponivelException {
        if (!"disponivel".equals(estado)) {
            throw new BicicletaIndisponivelException();
        }
        this.estado = "emUso";
        this.estacaoId = "nenhuma";
    }

    public void devolverParaEstacao(String estacaoDestinoId)
            throws EstacaoIdNulaException, AluguelNaoAtivoException {
        if (!"emUso".equals(estado)) {
            throw new AluguelNaoAtivoException();
        }
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoDestinoId, EstacaoIdNulaException::new);
        this.estado = "disponivel";
    }

    public void enviarParaManutencao(String estacaoDestinoId)
            throws EstacaoIdNulaException, AluguelNaoAtivoException {
        if (!"emUso".equals(estado)) {
            throw new AluguelNaoAtivoException();
        }
        this.estacaoId = ValidadorTexto.exigirNaoNulo(
                estacaoDestinoId, EstacaoIdNulaException::new);
        this.estado = "emManutencao";
    }

    public void lancarDefeito()
            throws BicicletaEmUsoException, BicicletaEmManutencaoException {
        if ("emUso".equals(estado)) {
            throw new BicicletaEmUsoException();
        }
        if ("emManutencao".equals(estado)) {
            throw new BicicletaEmManutencaoException();
        }
        this.estado = "emManutencao";
    }

    public void concluirManutencao() throws BicicletaNaoEmManutencaoException {
        if (!"emManutencao".equals(estado)) {
            throw new BicicletaNaoEmManutencaoException();
        }
        this.estado = "disponivel";
    }

    public String getAtributo(String atributo)
            throws AtributoNaoExisteException, BicicletaSemBateriaException {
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
            throws AtributoNaoExisteException, BicicletaSemBateriaException;
}
