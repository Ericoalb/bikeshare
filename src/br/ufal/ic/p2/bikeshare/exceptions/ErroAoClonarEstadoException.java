package br.ufal.ic.p2.bikeshare.exceptions;

public class ErroAoClonarEstadoException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ErroAoClonarEstadoException(String message, Throwable cause) {
        super(message, cause);
    }
}
