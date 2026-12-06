package br.ufal.ic.p2.bikeshare.exceptions;

public class ValorDeveSerNaoNegativoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ValorDeveSerNaoNegativoException() {
        super("Valor deve ser nao-negativo.");
    }
}
