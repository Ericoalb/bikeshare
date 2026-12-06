package br.ufal.ic.p2.bikeshare.exceptions;

public class ErroAoSalvarSistemaException extends BikeshareException {
    private static final long serialVersionUID = 1L;

    public ErroAoSalvarSistemaException(Throwable cause) {
        super("Erro ao salvar dados do sistema: " + cause.getMessage(), cause);
    }
}
