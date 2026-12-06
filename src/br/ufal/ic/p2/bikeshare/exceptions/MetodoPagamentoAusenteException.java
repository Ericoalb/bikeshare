package br.ufal.ic.p2.bikeshare.exceptions;

public class MetodoPagamentoAusenteException extends BikeshareException {
    public MetodoPagamentoAusenteException() {
        super("Metodo de pagamento nao cadastrado.");
    }
}
