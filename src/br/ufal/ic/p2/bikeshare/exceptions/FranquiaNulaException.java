package br.ufal.ic.p2.bikeshare.exceptions;

public class FranquiaNulaException extends BikeshareException {
    public FranquiaNulaException() {
        super("Franquia nao pode ser nula.");
    }
}
