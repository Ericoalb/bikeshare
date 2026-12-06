package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.BikeshareException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Supplier;

public class ValidadorNumerico {

    public static <E1 extends BikeshareException, E2 extends BikeshareException, E3 extends BikeshareException>
    double converterDouble(String valorStr,
                           Supplier<E1> erroNulo,
                           Supplier<E2> erroNumerico,
                           Supplier<E3> erroLimite,
                           double minimoInclusivo,
                           boolean estritamenteMaior) throws E1, E2, E3 {
        String texto = ValidadorTexto.exigirNaoNulo(valorStr, erroNulo);
        double valor;
        try {
            valor = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw erroNumerico.get();
        }
        if (!Double.isFinite(valor)) {
            throw erroNumerico.get();
        }
        if (estritamenteMaior ? valor <= minimoInclusivo : valor < minimoInclusivo) {
            throw erroLimite.get();
        }
        return valor;
    }

    public static <E1 extends BikeshareException, E2 extends BikeshareException, E3 extends BikeshareException>
    double converterValorMonetarioPositivo(String valorStr,
                                           Supplier<E1> erroNulo,
                                           Supplier<E2> erroNumerico,
                                           Supplier<E3> erroPositivo) throws E1, E2, E3 {
        double valor = converterDouble(valorStr, erroNulo, erroNumerico, erroPositivo, 0.0, true);
        double arredondado = BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
        if (arredondado <= 0.0) {
            throw erroPositivo.get();
        }
        return arredondado;
    }

    public static <E1 extends BikeshareException, E2 extends BikeshareException, E3 extends BikeshareException>
    int converterInteiro(String valorStr,
                         Supplier<E1> erroNulo,
                         Supplier<E2> erroNumerico,
                         Supplier<E3> erroLimite,
                         int minimoInclusivo,
                         int maximoInclusivo) throws E1, E2, E3 {
        String texto = ValidadorTexto.exigirNaoNulo(valorStr, erroNulo);
        if (!texto.matches("^[+-]?\\d+$")) {
            throw erroNumerico.get();
        }
        int valor;
        try {
            valor = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw erroNumerico.get();
        }
        if (valor < minimoInclusivo || valor > maximoInclusivo) {
            throw erroLimite.get();
        }
        return valor;
    }
}
