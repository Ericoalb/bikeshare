package br.ufal.ic.p2.bikeshare.config;

import br.ufal.ic.p2.bikeshare.exceptions.ConfiguracaoInvalidaException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Properties;

public class ConfiguracaoSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String ARQUIVO_CONFIG = "bikeshare.properties";

    private double tarifaAvulso = 0.50;
    private int franquiaAssinante = 60;
    private double excedenteAssinante = 0.30;
    private double mensalidadeAssinante = 30.0;
    private double adicionalEletrica = 0.20;
    private int bateriaMinima = 15;
    private long carenciaMinutos = 2;
    private long tempoMaximoMinutos = 1440;
    private double multaExpiracao = 10.0;

    public static ConfiguracaoSistema carregar() throws ConfiguracaoInvalidaException {
        ConfiguracaoSistema config = new ConfiguracaoSistema();
        File arquivo = new File(ARQUIVO_CONFIG);
        if (!arquivo.exists()) {
            return config;
        }
        Properties props = lerPropriedades(arquivo);
        config.aplicarPropriedades(props);
        return config;
    }

    private static Properties lerPropriedades(File arquivo) throws ConfiguracaoInvalidaException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(arquivo)) {
            props.load(fis);
            return props;
        } catch (IOException e) {
            throw new ConfiguracaoInvalidaException("Erro ao ler configuracoes: " + e.getMessage(), e);
        }
    }

    private void aplicarPropriedades(Properties props) throws ConfiguracaoInvalidaException {
        tarifaAvulso = lerDouble(props, "tarifa.avulso.porMinuto", tarifaAvulso, 0.0);
        franquiaAssinante = lerInt(props, "tarifa.assinante.franquiaMinutos", franquiaAssinante, 0);
        excedenteAssinante = lerDouble(
                props, "tarifa.assinante.excedentePorMinuto", excedenteAssinante, 0.0);
        mensalidadeAssinante = lerDouble(
                props, "tarifa.assinante.mensalidadePadrao", mensalidadeAssinante, 0.0);
        adicionalEletrica = lerDouble(
                props, "tarifa.eletrica.adicionalPorMinuto", adicionalEletrica, 0.0);
        bateriaMinima = lerInt(props, "bicicleta.eletrica.bateriaMinima", bateriaMinima, 0);
        carenciaMinutos = lerLong(props, "aluguel.carenciaMinutos", carenciaMinutos, 0);
        tempoMaximoMinutos = lerLong(props, "aluguel.tempoMaximoMinutos", tempoMaximoMinutos, 1);
        multaExpiracao = lerDouble(props, "aluguel.multaExpiracao", multaExpiracao, 0.0);
    }

    private double lerDouble(Properties props, String chave, double padrao, double minimo)
            throws ConfiguracaoInvalidaException {
        String valorStr = props.getProperty(chave);
        if (valorStr == null || valorStr.trim().isEmpty()) {
            return padrao;
        }
        try {
            double valor = Double.parseDouble(valorStr.trim().replace(',', '.'));
            if (!Double.isFinite(valor) || valor < minimo) {
                throw new ConfiguracaoInvalidaException("Parametro invalido: " + chave);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new ConfiguracaoInvalidaException("Parametro numerico invalido: " + chave, e);
        }
    }

    private int lerInt(Properties props, String chave, int padrao, int minimo)
            throws ConfiguracaoInvalidaException {
        return (int) lerLong(props, chave, padrao, minimo);
    }

    private long lerLong(Properties props, String chave, long padrao, long minimo)
            throws ConfiguracaoInvalidaException {
        String valorStr = props.getProperty(chave);
        if (valorStr == null || valorStr.trim().isEmpty()) {
            return padrao;
        }
        try {
            long valor = Long.parseLong(valorStr.trim());
            if (valor < minimo) {
                throw new ConfiguracaoInvalidaException("Parametro fora do limite: " + chave);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new ConfiguracaoInvalidaException("Parametro inteiro invalido: " + chave, e);
        }
    }

    public double getTarifaAvulso() { return tarifaAvulso; }
    public int getFranquiaAssinante() { return franquiaAssinante; }
    public double getExcedenteAssinante() { return excedenteAssinante; }
    public double getMensalidadeAssinante() { return mensalidadeAssinante; }
    public double getAdicionalEletrica() { return adicionalEletrica; }
    public int getBateriaMinima() { return bateriaMinima; }
    public long getCarenciaMinutos() { return carenciaMinutos; }
    public long getTempoMaximoMinutos() { return tempoMaximoMinutos; }
    public double getMultaExpiracao() { return multaExpiracao; }
}
