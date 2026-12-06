package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;

public class ValidadorEstacao {

    public static String validarNome(String nome) throws NomeNaoPodeSerNuloException {
        return ValidadorTexto.exigirNaoNulo(nome, NomeNaoPodeSerNuloException::new);
    }

    public static String validarEndereco(String endereco) throws EnderecoNuloException {
        return ValidadorTexto.exigirNaoNulo(endereco, EnderecoNuloException::new);
    }

    public static int validarCapacidade(String capacidadeStr)
            throws CapacidadeNulaException, CapacidadeNaoNumericaException,
                   CapacidadeNaoPositivaException {
        return ValidadorNumerico.converterInteiro(
                capacidadeStr,
                CapacidadeNulaException::new,
                CapacidadeNaoNumericaException::new,
                CapacidadeNaoPositivaException::new,
                1,
                Integer.MAX_VALUE
        );
    }
}
