package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.BikeshareException;
import java.util.function.Supplier;

public class ValidadorTexto {

    public static <E extends BikeshareException> String exigirNaoNulo(String valor, Supplier<E> erro) throws E {
        if (valor == null || valor.trim().isEmpty()) {
            throw erro.get();
        }
        return valor.trim();
    }
}
