package br.ufal.ic.p2.bikeshare.exceptions;

public class AluguelNaoAtivoException extends BikeshareException {
    public AluguelNaoAtivoException() {
        super("Aluguel nao esta em andamento.");
    }
}
