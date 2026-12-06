package br.ufal.ic.p2.bikeshare.exceptions;

public class ErroAoCarregarSistemaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ErroAoCarregarSistemaException(String message, Throwable cause) {
        super(message, cause);
    }
}
