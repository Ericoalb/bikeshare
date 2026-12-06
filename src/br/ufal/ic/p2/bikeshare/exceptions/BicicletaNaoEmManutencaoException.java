package br.ufal.ic.p2.bikeshare.exceptions;

public class BicicletaNaoEmManutencaoException extends BikeshareException {
    public BicicletaNaoEmManutencaoException() {
        super("Bicicleta nao esta em manutencao.");
    }
}
