package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Plano;
import java.util.Collection;

public class ValidadorPlano {

    public static Plano validarECriarPlano(String nome, String franquiaMinutos, String valorMinutoExcedente,
                                           String mensalidade, Collection<Plano> planosExistentes)
            throws NomeDoPlanoNaoPodeSerNuloException, PlanoJaExisteException,
                   FranquiaNaoPodeSerNulaException, FranquiaDeveSerNumericaException,
                   FranquiaDeveSerNaoNegativaException, ValorDoMinutoExcedenteNaoPodeSerNuloException,
                   ValorDoMinutoExcedenteDeveSerNumericoException, ValorDoMinutoExcedenteDeveSerNaoNegativoException,
                   MensalidadeNaoPodeSerNulaException, MensalidadeDeveSerNumericaException,
                   MensalidadeDeveSerNaoNegativaException {
        String nomeLimpo = validarNomeDisponivel(nome, planosExistentes);
        int franquia = ValidadorNumerico.converterInteiro(
                franquiaMinutos, FranquiaNaoPodeSerNulaException::new,
                FranquiaDeveSerNumericaException::new, FranquiaDeveSerNaoNegativaException::new,
                0, Integer.MAX_VALUE);
        double excedente = ValidadorNumerico.converterDouble(
                valorMinutoExcedente, ValorDoMinutoExcedenteNaoPodeSerNuloException::new,
                ValorDoMinutoExcedenteDeveSerNumericoException::new,
                ValorDoMinutoExcedenteDeveSerNaoNegativoException::new, 0.0, false);
        double valorMensalidade = ValidadorNumerico.converterDouble(
                mensalidade, MensalidadeNaoPodeSerNulaException::new,
                MensalidadeDeveSerNumericaException::new, MensalidadeDeveSerNaoNegativaException::new,
                0.0, false);
        return new Plano(nomeLimpo, franquia, excedente, valorMensalidade);
    }

    private static String validarNomeDisponivel(String nome, Collection<Plano> planosExistentes)
            throws NomeDoPlanoNaoPodeSerNuloException, PlanoJaExisteException {
        String nomeLimpo = ValidadorTexto.exigirNaoNulo(nome, NomeDoPlanoNaoPodeSerNuloException::new);
        if ("avulso".equalsIgnoreCase(nomeLimpo) || "assinante".equalsIgnoreCase(nomeLimpo)) {
            throw new PlanoJaExisteException();
        }
        for (Plano plano : planosExistentes) {
            if (plano.getNome().equalsIgnoreCase(nomeLimpo)) {
                throw new PlanoJaExisteException();
            }
        }
        return nomeLimpo;
    }
}
