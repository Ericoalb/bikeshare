package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioNaoPFException extends BikeshareException {
    public UsuarioNaoPFException() {
        super("Usuario nao eh pessoa fisica.");
    }
}
