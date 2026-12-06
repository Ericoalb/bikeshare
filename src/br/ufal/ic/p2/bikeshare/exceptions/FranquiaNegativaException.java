package br.ufal.ic.p2.bikeshare.exceptions;

public class FranquiaNegativaException extends BikeshareException {
    public FranquiaNegativaException() {
        super("Franquia deve ser nao-negativa.");
    }
}
