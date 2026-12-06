package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;

public abstract class MetodoPagamento implements Serializable {
    private static final long serialVersionUID = 1L;

    public abstract String getTipo();

    public void validarParaRetirada()
            throws MetodoDePagamentoNaoCadastradoException, SaldoInsuficienteException {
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

    public String getSaldoFormatado() throws UsuarioNaoUsaSaldoPreCarregadoException {
        throw new UsuarioNaoUsaSaldoPreCarregadoException();
    }

    public void adicionarSaldo(double valor)
            throws UsuarioNaoUsaSaldoPreCarregadoException, ValorDeveSerPositivoException {
        throw new UsuarioNaoUsaSaldoPreCarregadoException();
    }
}
