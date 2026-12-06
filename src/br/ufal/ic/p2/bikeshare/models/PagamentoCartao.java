package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorUsuario;
import br.ufal.ic.p2.bikeshare.exceptions.NumeroCartaoInvalidoException;
import br.ufal.ic.p2.bikeshare.exceptions.NumeroCartaoNuloException;
import br.ufal.ic.p2.bikeshare.exceptions.ValidadeCartaoInvalidaException;
import br.ufal.ic.p2.bikeshare.exceptions.ValidadeCartaoNulaException;

public class PagamentoCartao extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private final String numeroCartao;
    private final String validadeCartao;

    public PagamentoCartao(String numeroCartao, String validadeCartao)
            throws NumeroCartaoNuloException, NumeroCartaoInvalidoException,
                   ValidadeCartaoNulaException, ValidadeCartaoInvalidaException {
        this.numeroCartao = ValidadorUsuario.validarNumeroCartao(numeroCartao);
        this.validadeCartao = ValidadorUsuario.validarValidadeCartao(validadeCartao);
    }

    @Override
    public String getTipo() {
        return "cartao";
    }

    @Override
    public String getNumeroCartao() {
        return numeroCartao;
    }

    @Override
    public String getValidadeCartao() {
        return validadeCartao;
    }
}
