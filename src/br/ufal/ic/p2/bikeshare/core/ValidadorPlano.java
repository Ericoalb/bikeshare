package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Plano;
import java.util.Collection;

public class ValidadorPlano {

    public static Plano validarECriarPlano(String nome, String franquiaMinutos, String valorMinutoExcedente,
                                           String mensalidade, Collection<Plano> planosExistentes)
            throws NomePlanoNuloException, PlanoJaExisteException,
                   FranquiaNulaException, FranquiaNaoNumericaException,
                   FranquiaNegativaException, ExcedenteNuloException,
                   ExcedenteNaoNumericoException, ExcedenteNegativoException,
                   MensalidadeNulaException, MensalidadeNaoNumericaException,
                   MensalidadeNegativaException {
        String nomeLimpo = validarNomeDisponivel(nome, planosExistentes);
        int franquia = ValidadorNumerico.converterInteiro(
                franquiaMinutos, FranquiaNulaException::new,
                FranquiaNaoNumericaException::new, FranquiaNegativaException::new,
                0, Integer.MAX_VALUE);
        double excedente = ValidadorNumerico.converterDouble(
                valorMinutoExcedente, ExcedenteNuloException::new,
                ExcedenteNaoNumericoException::new,
                ExcedenteNegativoException::new, 0.0, false);
        double valorMensalidade = ValidadorNumerico.converterDouble(
                mensalidade, MensalidadeNulaException::new,
                MensalidadeNaoNumericaException::new, MensalidadeNegativaException::new,
                0.0, false);
        return new Plano(nomeLimpo, franquia, excedente, valorMensalidade);
    }

    private static String validarNomeDisponivel(String nome, Collection<Plano> planosExistentes)
            throws NomePlanoNuloException, PlanoJaExisteException {
        String nomeLimpo = ValidadorTexto.exigirNaoNulo(nome, NomePlanoNuloException::new);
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
