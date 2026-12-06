package br.ufal.ic.p2.bikeshare.exceptions;

public class ExcedenteNaoNumericoException extends BikeshareException {
    public ExcedenteNaoNumericoException() {
        super("Valor do minuto excedente deve ser numerico.");
    }
}
