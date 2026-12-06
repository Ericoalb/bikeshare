package br.ufal.ic.p2.bikeshare.exceptions;

public class ConfiguracaoInvalidaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ConfiguracaoInvalidaException(String message) {
        super(message);
    }

    public ConfiguracaoInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
