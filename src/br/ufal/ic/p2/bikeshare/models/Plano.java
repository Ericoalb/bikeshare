package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;

public class Plano implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nome;
    private final int franquiaMinutos;
    private final double valorMinutoExcedente;
    private final double mensalidade;

    public Plano(String nome, int franquiaMinutos, double valorMinutoExcedente, double mensalidade)
            throws NomeDoPlanoNaoPodeSerNuloException, FranquiaDeveSerNaoNegativaException,
                   ValorDoMinutoExcedenteDeveSerNaoNegativoException, MensalidadeDeveSerNaoNegativaException {
        this.nome = ValidadorTexto.exigirNaoNulo(nome, NomeDoPlanoNaoPodeSerNuloException::new);
        if (franquiaMinutos < 0) {
            throw new FranquiaDeveSerNaoNegativaException();
        }
        if (!Double.isFinite(valorMinutoExcedente) || valorMinutoExcedente < 0) {
            throw new ValorDoMinutoExcedenteDeveSerNaoNegativoException();
        }
        if (!Double.isFinite(mensalidade) || mensalidade < 0) {
            throw new MensalidadeDeveSerNaoNegativaException();
        }
        this.franquiaMinutos = franquiaMinutos;
        this.valorMinutoExcedente = valorMinutoExcedente;
        this.mensalidade = mensalidade;
    }

    public static Plano criarAvulso(ConfiguracaoSistema config) throws BikeshareException {
        return new Plano("avulso", 0, config.getTarifaAvulsoPorMinuto(), 0.0);
    }

    public static Plano criarAssinante(ConfiguracaoSistema config) throws BikeshareException {
        return new Plano(
                "assinante",
                config.getFranquiaAssinanteMinutos(),
                config.getTarifaAssinanteExcedentePorMinuto(),
                config.getMensalidadeAssinantePadrao());
    }

    public String getNome() { return nome; }
    public int getFranquiaMinutos() { return franquiaMinutos; }
    public double getValorMinutoExcedente() { return valorMinutoExcedente; }
    public double getMensalidade() { return mensalidade; }

    public double calcularValorBase(long minutos) {
        long excedente = Math.max(0, minutos - franquiaMinutos);
        return excedente * valorMinutoExcedente;
    }
}
