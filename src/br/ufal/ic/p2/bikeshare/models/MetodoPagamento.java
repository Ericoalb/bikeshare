package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;

public abstract class MetodoPagamento implements Serializable {
    private static final long serialVersionUID = 1L;

    public abstract String getTipo();

    public void validarParaRetirada()
            throws MetodoPagamentoAusenteException, SaldoInsuficienteException {
    }

    public void debitar(double valor) throws SaldoInsuficienteException {
    }

    public String getNumeroCartao() throws UsuarioNaoUsaCartaoException {
        throw new UsuarioNaoUsaCartaoException();
    }

    public String getValidadeCartao() throws UsuarioNaoUsaCartaoException {
        throw new UsuarioNaoUsaCartaoException();
    }

    public String getChavePix() throws UsuarioNaoUsaPixException {
        throw new UsuarioNaoUsaPixException();
    }

    public String getSaldoFormatado() throws UsuarioSemSaldoException {
        throw new UsuarioSemSaldoException();
    }

    public void adicionarSaldo(double valor)
            throws UsuarioSemSaldoException, ValorDeveSerPositivoException {
        throw new UsuarioSemSaldoException();
    }
}
