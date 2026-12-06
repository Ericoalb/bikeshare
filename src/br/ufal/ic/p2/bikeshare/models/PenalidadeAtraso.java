package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.*;

public class PenalidadeAtraso extends Penalidade {
    private static final long serialVersionUID = 1L;

    public PenalidadeAtraso(double valor)
            throws TipoDePenalidadeInvalidoException, ValorDeveSerPositivoException,
                   MotivoNaoPodeSerNuloException {
        super("atraso", valor, "Aluguel expirado");
    }

    public PenalidadeAtraso(double valor, String motivo)
            throws TipoDePenalidadeInvalidoException, ValorDeveSerPositivoException,
                   MotivoNaoPodeSerNuloException {
        super("atraso", valor, motivo);
    }
}
