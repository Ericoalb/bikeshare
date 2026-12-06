package br.ufal.ic.p2.bikeshare.exceptions;

public class BateriaForaDeFaixaException extends BikeshareException {
    public BateriaForaDeFaixaException() {
        super("Nivel de bateria deve estar entre 0 e 100.");
    }
}
