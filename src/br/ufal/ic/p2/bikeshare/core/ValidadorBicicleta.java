package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Estacao;

public class ValidadorBicicleta {

    public static Estacao validarEstacao(String estacaoId, RepositorioSistema repositorio)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                estacaoId, IdentificacaoEstacaoNaoPodeSerNulaException::new);
        Estacao estacao = repositorio.buscarEstacaoPorId(idLimpo);
        if (estacao == null) {
            throw new EstacaoNaoExisteException();
        }
        return estacao;
    }

    public static String validarBicicletaId(String bicicletaId)
            throws IdentificacaoBicicletaNaoPodeSerNulaException {
        return ValidadorTexto.exigirNaoNulo(
                bicicletaId, IdentificacaoBicicletaNaoPodeSerNulaException::new);
    }

    public static String validarBicicletaNova(String bicicletaId, RepositorioSistema repositorio)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaJaExisteException {
        String idLimpo = validarBicicletaId(bicicletaId);
        if (repositorio.contemBicicleta(idLimpo)) {
            throw new BicicletaJaExisteException();
        }
        return idLimpo;
    }

    public static int validarNivelBateria(String nivelBateria)
            throws NivelBateriaNaoPodeSerNuloException, NivelBateriaDeveSerNumericoException,
                   NivelBateriaDeveEstarEntre0E100Exception {
        return ValidadorNumerico.converterInteiro(
                nivelBateria,
                NivelBateriaNaoPodeSerNuloException::new,
                NivelBateriaDeveSerNumericoException::new,
                NivelBateriaDeveEstarEntre0E100Exception::new,
                0,
                100
        );
    }
}
