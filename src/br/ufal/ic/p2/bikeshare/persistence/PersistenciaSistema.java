package br.ufal.ic.p2.bikeshare.persistence;

import br.ufal.ic.p2.bikeshare.core.RepositorioSistema;
import br.ufal.ic.p2.bikeshare.exceptions.ErroAoCarregarSistemaException;
import br.ufal.ic.p2.bikeshare.exceptions.ErroAoSalvarSistemaException;
import java.io.*;

public class PersistenciaSistema {

    private static final String ARQUIVO_DADOS = "bikeshare_data.ser";

    public static void salvar(RepositorioSistema repositorio) throws ErroAoSalvarSistemaException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
            oos.writeObject(repositorio);
        } catch (IOException e) {
            throw new ErroAoSalvarSistemaException(e);
        }
    }

    public static RepositorioSistema carregar() throws ErroAoCarregarSistemaException {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return new RepositorioSistema();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            RepositorioSistema repositorio = (RepositorioSistema) ois.readObject();
            repositorio.garantirInicializacao();
            return repositorio;
        } catch (IOException | ClassNotFoundException e) {
            throw new ErroAoCarregarSistemaException(
                    "Erro ao carregar dados do sistema: " + e.getMessage(), e);
        }
    }
}
