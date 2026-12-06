package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioSemSaldoException extends BikeshareException {
    public UsuarioSemSaldoException() {
        super("Usuario nao usa saldo pre-carregado.");
    }
}
