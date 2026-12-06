package br.ufal.ic.p2.bikeshare.exceptions;

public class FranquiaNaoNumericaException extends BikeshareException {
    public FranquiaNaoNumericaException() {
        super("Franquia deve ser numerica.");
    }
}
