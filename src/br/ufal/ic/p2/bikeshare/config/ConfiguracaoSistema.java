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

    private double tarifaAvulsoPorMinuto = 0.50;
    private int franquiaAssinanteMinutos = 60;
    private double tarifaAssinanteExcedentePorMinuto = 0.30;
    private double mensalidadeAssinantePadrao = 30.0;
    private double tarifaEletricaAdicionalPorMinuto = 0.20;
    private int bateriaMinimaEletrica = 15;
    private long carenciaMinutos = 2;
    private long tempoMaximoAluguelMinutos = 1440;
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
        tarifaAvulsoPorMinuto = lerDouble(props, "tarifa.avulso.porMinuto", tarifaAvulsoPorMinuto, 0.0);
        franquiaAssinanteMinutos = lerInt(props, "tarifa.assinante.franquiaMinutos", franquiaAssinanteMinutos, 0);
        tarifaAssinanteExcedentePorMinuto = lerDouble(
                props, "tarifa.assinante.excedentePorMinuto", tarifaAssinanteExcedentePorMinuto, 0.0);
        mensalidadeAssinantePadrao = lerDouble(
                props, "tarifa.assinante.mensalidadePadrao", mensalidadeAssinantePadrao, 0.0);
        tarifaEletricaAdicionalPorMinuto = lerDouble(
                props, "tarifa.eletrica.adicionalPorMinuto", tarifaEletricaAdicionalPorMinuto, 0.0);
        bateriaMinimaEletrica = lerInt(props, "bicicleta.eletrica.bateriaMinima", bateriaMinimaEletrica, 0);
        carenciaMinutos = lerLong(props, "aluguel.carenciaMinutos", carenciaMinutos, 0);
        tempoMaximoAluguelMinutos = lerLong(props, "aluguel.tempoMaximoMinutos", tempoMaximoAluguelMinutos, 1);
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

    public double getTarifaAvulsoPorMinuto() { return tarifaAvulsoPorMinuto; }
    public int getFranquiaAssinanteMinutos() { return franquiaAssinanteMinutos; }
    public double getTarifaAssinanteExcedentePorMinuto() { return tarifaAssinanteExcedentePorMinuto; }
    public double getMensalidadeAssinantePadrao() { return mensalidadeAssinantePadrao; }
    public double getTarifaEletricaAdicionalPorMinuto() { return tarifaEletricaAdicionalPorMinuto; }
    public int getBateriaMinimaEletrica() { return bateriaMinimaEletrica; }
    public long getCarenciaMinutos() { return carenciaMinutos; }
    public long getTempoMaximoAluguelMinutos() { return tempoMaximoAluguelMinutos; }
    public double getMultaExpiracao() { return multaExpiracao; }
}
