package br.ufal.ic.p2.bikeshare.exceptions;

public class BateriaNaoNumericaException extends BikeshareException {
    public BateriaNaoNumericaException() {
        super("Nivel de bateria deve ser numerico.");
    }
}
