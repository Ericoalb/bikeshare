package br.ufal.ic.p2.bikeshare.exceptions;

public class DevolucaoAntesRetiradaException extends BikeshareException {
    public DevolucaoAntesRetiradaException() {
        super("Data de devolucao anterior a data de retirada.");
    }
}
