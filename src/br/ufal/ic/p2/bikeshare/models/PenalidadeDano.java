package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.*;

public class PenalidadeDano extends Penalidade {
    private static final long serialVersionUID = 1L;

    public PenalidadeDano(double valor, String motivo)
            throws TipoDePenalidadeInvalidoException, ValorDeveSerPositivoException,
                   MotivoNaoPodeSerNuloException {
        super("dano", valor, motivo);
    }
}
