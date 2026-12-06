package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorUsuario;
import br.ufal.ic.p2.bikeshare.exceptions.NumeroDoCartaoInvalidoException;
import br.ufal.ic.p2.bikeshare.exceptions.NumeroDoCartaoNaoPodeSerNuloException;
import br.ufal.ic.p2.bikeshare.exceptions.ValidadeDoCartaoInvalidaException;
import br.ufal.ic.p2.bikeshare.exceptions.ValidadeDoCartaoNaoPodeSerNulaException;

public class MetodoPagamentoCartao extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private final String numeroCartao;
    private final String validadeCartao;

    public MetodoPagamentoCartao(String numeroCartao, String validadeCartao)
            throws NumeroDoCartaoNaoPodeSerNuloException, NumeroDoCartaoInvalidoException,
                   ValidadeDoCartaoNaoPodeSerNulaException, ValidadeDoCartaoInvalidaException {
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
