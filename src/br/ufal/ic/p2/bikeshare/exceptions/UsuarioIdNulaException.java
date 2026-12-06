package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioIdNulaException extends BikeshareException {
    public UsuarioIdNulaException() {
        super("Identificacao do usuario nao pode ser nula.");
    }
}
