package br.ufal.ic.p2.bikeshare.exceptions;

public class NumeroCartaoInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NumeroCartaoInvalidoException() {
        super("Numero do cartao invalido.");
    }
}
