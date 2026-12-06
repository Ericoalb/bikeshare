package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Estacao;

public class ValidadorBicicleta {

    public static Estacao validarEstacao(String estacaoId, RepositorioSistema repositorio)
            throws EstacaoIdNulaException, EstacaoNaoExisteException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                estacaoId, EstacaoIdNulaException::new);
        Estacao estacao = repositorio.buscarEstacaoPorId(idLimpo);
        if (estacao == null) {
            throw new EstacaoNaoExisteException();
        }
        return estacao;
    }

    public static String validarBicicletaId(String bicicletaId)
            throws BicicletaIdNulaException {
        return ValidadorTexto.exigirNaoNulo(
                bicicletaId, BicicletaIdNulaException::new);
    }

    public static String validarBicicletaNova(String bicicletaId, RepositorioSistema repositorio)
            throws BicicletaIdNulaException, BicicletaJaExisteException {
        String idLimpo = validarBicicletaId(bicicletaId);
        if (repositorio.contemBicicleta(idLimpo)) {
            throw new BicicletaJaExisteException();
        }
        return idLimpo;
    }

    public static int validarNivelBateria(String nivelBateria)
            throws BateriaNulaException, BateriaNaoNumericaException,
                   BateriaForaDeFaixaException {
        return ValidadorNumerico.converterInteiro(
                nivelBateria,
                BateriaNulaException::new,
                BateriaNaoNumericaException::new,
                BateriaForaDeFaixaException::new,
                0,
                100
        );
    }
}
