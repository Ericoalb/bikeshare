package br.ufal.ic.p2.bikeshare.exceptions;

public class UsuarioComAluguelAtivoException extends BikeshareException {
    public UsuarioComAluguelAtivoException() {
        super("Nao e possivel remover usuario com aluguel em andamento.");
    }
}
