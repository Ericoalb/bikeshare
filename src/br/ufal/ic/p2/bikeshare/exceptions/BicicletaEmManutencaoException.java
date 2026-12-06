package br.ufal.ic.p2.bikeshare.exceptions;

public class BicicletaEmManutencaoException extends BikeshareException {
    public BicicletaEmManutencaoException() {
        super("Bicicleta ja esta em manutencao.");
    }
}
