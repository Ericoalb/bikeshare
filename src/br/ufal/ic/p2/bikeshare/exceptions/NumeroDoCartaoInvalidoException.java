package br.ufal.ic.p2.bikeshare.exceptions;

public class NumeroDoCartaoInvalidoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public NumeroDoCartaoInvalidoException() {
        super("Numero do cartao invalido.");
    }
}
