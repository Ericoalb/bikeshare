package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class BicicletaEletrica extends Bicicleta {
    private static final long serialVersionUID = 1L;

    private int nivelBateria;

    public BicicletaEletrica(String id, String estacaoId, int nivelBateria)
            throws BicicletaIdNulaException, TipoInvalidoException,
                   EstacaoIdNulaException, BateriaForaDeFaixaException {
        super(id, "eletrica", estacaoId);
        setNivelBateria(nivelBateria);
    }

    public int getNivelBateria() { return nivelBateria; }

    public void setNivelBateria(int nivelBateria) throws BateriaForaDeFaixaException {
        if (nivelBateria < 0 || nivelBateria > 100) {
            throw new BateriaForaDeFaixaException();
        }
        this.nivelBateria = nivelBateria;
    }

    @Override
    public boolean isDisponivelParaUso(ConfiguracaoSistema config) {
        return "disponivel".equals(getEstado()) && nivelBateria >= config.getBateriaMinima();
    }

    @Override
    public void validarRetirada(ConfiguracaoSistema config)
            throws BicicletaIndisponivelException, BateriaInsuficienteException {
        super.validarRetirada(config);
        if (nivelBateria < config.getBateriaMinima()) {
            throw new BateriaInsuficienteException();
        }
    }

    @Override
    public double calcularAdicional(long minutos, ConfiguracaoSistema config) {
        return minutos * config.getAdicionalEletrica();
    }

    @Override
    protected String getAtributoEspecifico(String atributo) throws AtributoNaoExisteException {
        if ("nivelBateria".equals(atributo)) {
            return String.valueOf(nivelBateria);
        }
        throw new AtributoNaoExisteException();
    }
}
