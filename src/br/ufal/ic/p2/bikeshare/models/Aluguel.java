package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Aluguel implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_SAIDA = DateTimeFormatter.ofPattern("d/M/yyyy H:mm");

    private final String id;
    private final String usuarioId;
    private final String bicicletaId;
    private final String estacaoOrigemId;
    private String estacaoDestinoId;
    private final LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private String estado = "emAndamento";
    private Double valorCobrado = null;

    public Aluguel(String id, String usuarioId, String bicicletaId, String estacaoOrigemId, LocalDateTime dataInicio)
            throws IdentificacaoAluguelNaoPodeSerNulaException, IdentificacaoUsuarioNaoPodeSerNulaException,
                   IdentificacaoBicicletaNaoPodeSerNulaException, IdentificacaoEstacaoNaoPodeSerNulaException,
                   DataNaoPodeSerNulaException {
        this.id = ValidadorTexto.exigirNaoNulo(id, IdentificacaoAluguelNaoPodeSerNulaException::new);
        this.usuarioId = ValidadorTexto.exigirNaoNulo(
                usuarioId, IdentificacaoUsuarioNaoPodeSerNulaException::new);
        this.bicicletaId = ValidadorTexto.exigirNaoNulo(
                bicicletaId, IdentificacaoBicicletaNaoPodeSerNulaException::new);
        this.estacaoOrigemId = ValidadorTexto.exigirNaoNulo(
                estacaoOrigemId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
        if (dataInicio == null) {
            throw new DataNaoPodeSerNulaException();
        }
        this.dataInicio = dataInicio;
    }

    public String getId() { return id; }
    public String getUsuarioId() { return usuarioId; }
    public String getBicicletaId() { return bicicletaId; }
    public String getEstacaoOrigemId() { return estacaoOrigemId; }
    public String getEstacaoDestinoId() { return estacaoDestinoId; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public LocalDateTime getDataFim() { return dataFim; }
    public String getEstado() { return estado; }
    public Double getValorCobrado() { return valorCobrado; }

    public boolean isEmAndamento() { return "emAndamento".equals(estado); }

    public void finalizar(String estacaoDestinoId, LocalDateTime dataFim, double valorCobrado)
            throws AluguelNaoEstaEmAndamentoException, IdentificacaoEstacaoNaoPodeSerNulaException,
                   DataNaoPodeSerNulaException, ValorDeveSerNaoNegativoException {
        if (!Double.isFinite(valorCobrado) || valorCobrado < 0.0) {
            throw new ValorDeveSerNaoNegativoException();
        }
        encerrarComEstado("finalizado", estacaoDestinoId, dataFim, valorCobrado);
    }

    public void cancelar(String estacaoDestinoId, LocalDateTime dataFim)
            throws AluguelNaoEstaEmAndamentoException, IdentificacaoEstacaoNaoPodeSerNulaException,
                   DataNaoPodeSerNulaException {
        encerrarComEstado("cancelado", estacaoDestinoId, dataFim, 0.0);
    }

    public void expirar(String estacaoDestinoId, LocalDateTime dataFim)
            throws AluguelNaoEstaEmAndamentoException, IdentificacaoEstacaoNaoPodeSerNulaException,
                   DataNaoPodeSerNulaException {
        encerrarComEstado("expirado", estacaoDestinoId, dataFim, 0.0);
    }

    private void encerrarComEstado(String novoEstado, String destinoId, LocalDateTime fim, double valor)
            throws AluguelNaoEstaEmAndamentoException, IdentificacaoEstacaoNaoPodeSerNulaException,
                   DataNaoPodeSerNulaException {
        if (!isEmAndamento()) {
            throw new AluguelNaoEstaEmAndamentoException();
        }
        String destino = ValidadorTexto.exigirNaoNulo(
                destinoId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
        if (fim == null) {
            throw new DataNaoPodeSerNulaException();
        }
        this.estado = novoEstado;
        this.estacaoDestinoId = destino;
        this.dataFim = fim;
        this.valorCobrado = valor;
    }

    public static String formatarData(LocalDateTime dt) {
        return dt == null ? "" : dt.format(FORMATO_SAIDA);
    }

    public String getAtributo(String atributo)
            throws AtributoNaoExisteException, AluguelAindaEstaEmAndamentoException {
        if (atributo == null || atributo.trim().isEmpty()) {
            throw new AtributoNaoExisteException();
        }
        switch (atributo) {
            case "estado": return getEstado();
            case "usuario": return getUsuarioId();
            case "bicicleta": return getBicicletaId();
            case "estacaoOrigem": return getEstacaoOrigemId();
            case "inicio": return formatarData(dataInicio);
            case "fim":
            case "estacaoDestino":
            case "valorCobrado":
                return obterAtributoEncerrado(atributo);
            default: throw new AtributoNaoExisteException();
        }
    }

    private String obterAtributoEncerrado(String atributo) throws AluguelAindaEstaEmAndamentoException {
        if (isEmAndamento()) {
            throw new AluguelAindaEstaEmAndamentoException();
        }
        if ("fim".equals(atributo)) return formatarData(dataFim);
        if ("estacaoDestino".equals(atributo)) return estacaoDestinoId;
        return String.format(Locale.GERMAN, "%.2f", valorCobrado != null ? valorCobrado : 0.0);
    }
}
