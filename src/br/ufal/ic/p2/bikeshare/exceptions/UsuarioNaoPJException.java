package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioNaoPJException extends BikeshareException {
    public UsuarioNaoPJException() {
        super("Usuario nao eh pessoa juridica.");
    }
}
