package br.ufal.ic.p2.bikeshare.exceptions;

public class CnpjInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public CnpjInvalidoException() {
        super("CNPJ invalido.");
    }
}
