package br.ufal.ic.p2.bikeshare.exceptions;

public class EstacaoIdNulaException extends BikeshareException {
    public EstacaoIdNulaException() {
        super("Identificacao da estacao nao pode ser nula.");
    }
}
