package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.MetodoPagamentoAusenteException;

public class PagamentoAusente extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    @Override
    public String getTipo() {
        return "nenhum";
    }

    @Override
    public void validarParaRetirada() throws MetodoPagamentoAusenteException {
        throw new MetodoPagamentoAusenteException();
    }
}
