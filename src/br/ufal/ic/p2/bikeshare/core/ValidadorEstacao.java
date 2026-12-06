package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;

public class ValidadorEstacao {

    public static String validarNome(String nome) throws NomeNaoPodeSerNuloException {
        return ValidadorTexto.exigirNaoNulo(nome, NomeNaoPodeSerNuloException::new);
    }

    public static String validarEndereco(String endereco) throws EnderecoNaoPodeSerNuloException {
        return ValidadorTexto.exigirNaoNulo(endereco, EnderecoNaoPodeSerNuloException::new);
    }

    public static int validarCapacidade(String capacidadeStr)
            throws CapacidadeNaoPodeSerNulaException, CapacidadeDeveSerNumericaException,
                   CapacidadeDeveSerPositivaException {
        return ValidadorNumerico.converterInteiro(
                capacidadeStr,
                CapacidadeNaoPodeSerNulaException::new,
                CapacidadeDeveSerNumericaException::new,
                CapacidadeDeveSerPositivaException::new,
                1,
                Integer.MAX_VALUE
        );
    }
}
