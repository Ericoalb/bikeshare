package br.ufal.ic.p2.bikeshare.exceptions;

public class BicicletaEmUsoException extends BikeshareException {
    public BicicletaEmUsoException() {
        super("Nao e possivel lancar defeito em bicicleta em uso.");
    }
}
