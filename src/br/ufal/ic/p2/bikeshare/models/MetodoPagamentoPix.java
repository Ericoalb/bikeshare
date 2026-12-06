package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.ChavePixNaoPodeSerNulaException;

public class MetodoPagamentoPix extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private final String chavePix;

    public MetodoPagamentoPix(String chavePix) throws ChavePixNaoPodeSerNulaException {
        this.chavePix = ValidadorTexto.exigirNaoNulo(chavePix, ChavePixNaoPodeSerNulaException::new);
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
