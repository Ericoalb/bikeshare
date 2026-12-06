package br.ufal.ic.p2.bikeshare.exceptions;

public class ExcedenteNuloException extends BikeshareException {
    public ExcedenteNuloException() {
        super("Valor do minuto excedente nao pode ser nulo.");
    }
}
