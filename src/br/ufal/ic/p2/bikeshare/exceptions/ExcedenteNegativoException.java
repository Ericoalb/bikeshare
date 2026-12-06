package br.ufal.ic.p2.bikeshare.exceptions;

public class ExcedenteNegativoException extends BikeshareException {
    public ExcedenteNegativoException() {
        super("Valor do minuto excedente deve ser nao-negativo.");
    }
}
