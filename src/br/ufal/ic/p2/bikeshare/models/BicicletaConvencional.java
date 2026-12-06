package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class BicicletaConvencional extends Bicicleta {
    private static final long serialVersionUID = 1L;

    public BicicletaConvencional(String id, String estacaoId)
            throws BicicletaIdNulaException, TipoInvalidoException,
                   EstacaoIdNulaException {
        super(id, "convencional", estacaoId);
    }

    @Override
    public boolean isDisponivelParaUso(ConfiguracaoSistema config) {
        return "disponivel".equals(getEstado());
    }

    @Override
    public double calcularAdicional(long minutos, ConfiguracaoSistema config) {
        return 0.0;
    }

    @Override
    protected String getAtributoEspecifico(String atributo)
            throws AtributoNaoExisteException, BicicletaSemBateriaException {
        if ("nivelBateria".equals(atributo)) {
            throw new BicicletaSemBateriaException();
        }
        throw new AtributoNaoExisteException();
    }
}
