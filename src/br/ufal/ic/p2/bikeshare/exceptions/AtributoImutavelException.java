package br.ufal.ic.p2.bikeshare.exceptions;

public class AtributoImutavelException extends BikeshareException {
    public AtributoImutavelException() {
        super("Atributo nao pode ser alterado.");
    }
}
