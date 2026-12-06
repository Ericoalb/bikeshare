package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.BikeshareException;
import br.ufal.ic.p2.bikeshare.exceptions.ErroAoClonarEstadoException;
import br.ufal.ic.p2.bikeshare.exceptions.NaoHaComandoADesfazerException;
import br.ufal.ic.p2.bikeshare.exceptions.NaoHaComandoARefazerException;
import java.util.Stack;

public class ControleTransacional {

    @FunctionalInterface
    public interface CapturadorEstado {
        byte[] capturar() throws ErroAoClonarEstadoException;
    }

    @FunctionalInterface
    public interface RestauradorEstado {
        void restaurar(byte[] bytes) throws ErroAoClonarEstadoException;
    }

    private Stack<byte[]> undoStack = new Stack<>();
    private Stack<byte[]> redoStack = new Stack<>();

    public synchronized void inicializar() {
        if (undoStack == null) undoStack = new Stack<>();
        if (redoStack == null) redoStack = new Stack<>();
    }

    public synchronized <T> T executar(OperacaoTransacional<T> comando,
                                       CapturadorEstado capturador,
                                       RestauradorEstado restaurador) throws BikeshareException {
        inicializar();
        byte[] estadoAnterior = capturador.capturar();
        try {
            T resultado = comando.executar();
            undoStack.push(estadoAnterior);
            redoStack.clear();
            return resultado;
        } catch (BikeshareException | RuntimeException excecao) {
            restaurador.restaurar(estadoAnterior);
            throw excecao;
        }
    }

    public synchronized void undo(CapturadorEstado capturador,
                                  RestauradorEstado restaurador)
            throws NaoHaComandoADesfazerException, ErroAoClonarEstadoException {
        inicializar();
        if (undoStack.isEmpty()) {
            throw new NaoHaComandoADesfazerException();
        }
        byte[] estadoAtual = capturador.capturar();
        byte[] estadoAnterior = undoStack.pop();
        redoStack.push(estadoAtual);
        restaurador.restaurar(estadoAnterior);
    }

    public synchronized void redo(CapturadorEstado capturador,
                                  RestauradorEstado restaurador)
            throws NaoHaComandoARefazerException, ErroAoClonarEstadoException {
        inicializar();
        if (redoStack.isEmpty()) {
            throw new NaoHaComandoARefazerException();
        }
        byte[] estadoAtual = capturador.capturar();
        byte[] estadoProximo = redoStack.pop();
        undoStack.push(estadoAtual);
        restaurador.restaurar(estadoProximo);
    }
}
