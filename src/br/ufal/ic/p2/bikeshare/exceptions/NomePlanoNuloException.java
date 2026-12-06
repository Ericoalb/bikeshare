package br.ufal.ic.p2.bikeshare.exceptions;

public class NomePlanoNuloException extends BikeshareException {
    public NomePlanoNuloException() {
        super("Nome do plano nao pode ser nulo.");
    }
}
