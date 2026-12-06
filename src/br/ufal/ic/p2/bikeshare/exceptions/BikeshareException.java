package br.ufal.ic.p2.bikeshare.exceptions;

public class BikeshareException extends Exception {
    private static final long serialVersionUID = 1L;

    public BikeshareException(String message) {
        super(message);
    }

    public BikeshareException(String message, Throwable cause) {
        super(message, cause);
    }
}
