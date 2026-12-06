package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.*;

public class PenalidadeUsoIndevido extends Penalidade {
    private static final long serialVersionUID = 1L;

    public PenalidadeUsoIndevido(double valor, String motivo)
            throws TipoDePenalidadeInvalidoException, ValorDeveSerPositivoException,
                   MotivoNaoPodeSerNuloException {
        super("usoIndevido", valor, motivo);
    }
}
