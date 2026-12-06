package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioComAluguelException extends BikeshareException {
    public UsuarioComAluguelException() {
        super("Usuario ja possui um aluguel em andamento.");
    }
}
