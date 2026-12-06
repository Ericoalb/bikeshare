package br.ufal.ic.p2.bikeshare.exceptions;

public class BateriaNulaException extends BikeshareException {
    public BateriaNulaException() {
        super("Nivel de bateria nao pode ser nulo.");
    }
}
