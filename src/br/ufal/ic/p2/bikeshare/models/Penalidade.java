package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;

public abstract class Penalidade implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String tipo;
    private final double valor;
    private final String motivo;

    public Penalidade(String tipo, double valor, String motivo)
            throws TipoDePenalidadeInvalidoException, ValorDeveSerPositivoException,
                   MotivoNaoPodeSerNuloException {
        this.tipo = ValidadorTexto.exigirNaoNulo(tipo, TipoDePenalidadeInvalidoException::new);
        if (!Double.isFinite(valor) || valor <= 0.0) {
            throw new ValorDeveSerPositivoException();
        }
        this.motivo = ValidadorTexto.exigirNaoNulo(motivo, MotivoNaoPodeSerNuloException::new);
        this.valor = valor;
    }

    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public String getMotivo() { return motivo; }
}
