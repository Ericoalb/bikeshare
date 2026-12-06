package br.ufal.ic.p2.bikeshare.exceptions;

public class BicicletaForaDaEstacaoException extends BikeshareException {
    public BicicletaForaDaEstacaoException() {
        super("Bicicleta nao esta nesta estacao.");
    }
}
