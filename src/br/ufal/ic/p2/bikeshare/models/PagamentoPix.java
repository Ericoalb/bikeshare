package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.ChavePixNulaException;

public class PagamentoPix extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private final String chavePix;

    public PagamentoPix(String chavePix) throws ChavePixNulaException {
        this.chavePix = ValidadorTexto.exigirNaoNulo(chavePix, ChavePixNulaException::new);
    }

    @Override
    public String getTipo() {
        return "pix";
    }

    @Override
    public String getChavePix() {
        return chavePix;
    }
}
