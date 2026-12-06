package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.BikeshareException;

@FunctionalInterface
public interface OperacaoTransacional<T> {
    T executar() throws BikeshareException;
}
