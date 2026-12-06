package br.ufal.ic.p2.bikeshare.exceptions;

public class DataFinalAnteriorException extends BikeshareException {
    public DataFinalAnteriorException() {
        super("Data final anterior a data inicial.");
    }
}
