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
            throws NomePlanoNuloException, FranquiaNegativaException,
                   ExcedenteNegativoException, MensalidadeNegativaException {
        this.nome = ValidadorTexto.exigirNaoNulo(nome, NomePlanoNuloException::new);
        if (franquiaMinutos < 0) {
            throw new FranquiaNegativaException();
        }
        if (!Double.isFinite(valorMinutoExcedente) || valorMinutoExcedente < 0) {
            throw new ExcedenteNegativoException();
        }
        if (!Double.isFinite(mensalidade) || mensalidade < 0) {
            throw new MensalidadeNegativaException();
        }
        this.franquiaMinutos = franquiaMinutos;
        this.valorMinutoExcedente = valorMinutoExcedente;
        this.mensalidade = mensalidade;
    }

    public static Plano criarAvulso(ConfiguracaoSistema config) throws BikeshareException {
        return new Plano("avulso", 0, config.getTarifaAvulso(), 0.0);
    }

    public static Plano criarAssinante(ConfiguracaoSistema config) throws BikeshareException {
        return new Plano(
                "assinante",
                config.getFranquiaAssinante(),
                config.getExcedenteAssinante(),
                config.getMensalidadeAssinante());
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
