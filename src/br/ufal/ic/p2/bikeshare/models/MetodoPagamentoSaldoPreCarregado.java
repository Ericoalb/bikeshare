package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.exceptions.SaldoInsuficienteException;
import br.ufal.ic.p2.bikeshare.exceptions.ValorDeveSerPositivoException;
import java.util.Locale;

public class MetodoPagamentoSaldoPreCarregado extends MetodoPagamento {
    private static final long serialVersionUID = 1L;

    private double saldo = 0.0;

    @Override
    public String getTipo() {
        return "saldoPreCarregado";
    }

    @Override
    public void validarParaRetirada() throws SaldoInsuficienteException {
        if (saldo <= 0.0) {
            throw new SaldoInsuficienteException();
        }
    }

    @Override
    public void debitar(double valor) throws SaldoInsuficienteException {
        if (saldo < valor) {
            throw new SaldoInsuficienteException();
        }
        saldo -= valor;
    }

    @Override
    public void adicionarSaldo(double valor) throws ValorDeveSerPositivoException {
        if (!Double.isFinite(valor) || valor <= 0.0) {
            throw new ValorDeveSerPositivoException();
        }
        saldo += valor;
    }

    @Override
    public String getSaldoFormatado() {
        return String.format(Locale.GERMAN, "%.2f", saldo);
    }
}
