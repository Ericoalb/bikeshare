package br.ufal.ic.p2.bikeshare.exceptions;

public class DescricaoNulaException extends BikeshareException {
    public DescricaoNulaException() {
        super("Descricao nao pode ser nula.");
    }
}
