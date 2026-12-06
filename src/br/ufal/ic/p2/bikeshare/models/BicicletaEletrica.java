package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class BicicletaEletrica extends Bicicleta {
    private static final long serialVersionUID = 1L;

    private int nivelBateria;

    public BicicletaEletrica(String id, String estacaoId, int nivelBateria)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, TipoInvalidoException,
                   IdentificacaoEstacaoNaoPodeSerNulaException, NivelBateriaDeveEstarEntre0E100Exception {
        super(id, "eletrica", estacaoId);
        setNivelBateria(nivelBateria);
    }

    public int getNivelBateria() { return nivelBateria; }

    public void setNivelBateria(int nivelBateria) throws NivelBateriaDeveEstarEntre0E100Exception {
        if (nivelBateria < 0 || nivelBateria > 100) {
            throw new NivelBateriaDeveEstarEntre0E100Exception();
        }
        this.nivelBateria = nivelBateria;
    }

    @Override
    public boolean isDisponivelParaUso(ConfiguracaoSistema config) {
        return "disponivel".equals(getEstado()) && nivelBateria >= config.getBateriaMinimaEletrica();
    }

    @Override
    public void validarDisponibilidadeParaRetirada(ConfiguracaoSistema config)
            throws BicicletaNaoEstaDisponivelException, NivelDeBateriaInsuficienteException {
        super.validarDisponibilidadeParaRetirada(config);
        if (nivelBateria < config.getBateriaMinimaEletrica()) {
            throw new NivelDeBateriaInsuficienteException();
        }
    }

    @Override
    public double calcularTarifaAdicional(long minutos, ConfiguracaoSistema config) {
        return minutos * config.getTarifaEletricaAdicionalPorMinuto();
    }

    @Override
    protected String getAtributoEspecifico(String atributo) throws AtributoNaoExisteException {
        if ("nivelBateria".equals(atributo)) {
            return String.valueOf(nivelBateria);
        }
        throw new AtributoNaoExisteException();
    }
}
