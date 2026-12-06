package br.ufal.ic.p2.bikeshare.exceptions;

public class AluguelIdNulaException extends BikeshareException {
    public AluguelIdNulaException() {
        super("Identificacao do aluguel nao pode ser nula.");
    }
}
