package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.models.*;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class RepositorioSistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private int proximoIdUsuario = 1;
    private Map<String, Estacao> estacoes = new LinkedHashMap<>();
    private int proximoIdEstacao = 1;
    private Map<String, Bicicleta> bicicletas = new LinkedHashMap<>();
    private Map<String, Aluguel> alugueis = new LinkedHashMap<>();
    private int proximoIdAluguel = 1;
    private Map<String, Plano> planos = new LinkedHashMap<>();

    public void garantirInicializacao() {
        if (usuarios == null) usuarios = new LinkedHashMap<>();
        if (estacoes == null) estacoes = new LinkedHashMap<>();
        if (bicicletas == null) bicicletas = new LinkedHashMap<>();
        if (alugueis == null) alugueis = new LinkedHashMap<>();
        if (planos == null) planos = new LinkedHashMap<>();
    }

    public void zerar() {
        garantirInicializacao();
        usuarios.clear();
        proximoIdUsuario = 1;
        estacoes.clear();
        proximoIdEstacao = 1;
        bicicletas.clear();
        alugueis.clear();
        proximoIdAluguel = 1;
        planos.clear();
    }

    public String gerarProximoIdUsuario() { return "U" + proximoIdUsuario++; }
    public Usuario buscarUsuarioPorId(String id) { return usuarios.get(id); }
    public void registrarUsuario(Usuario usuario) { usuarios.put(usuario.getId(), usuario); }
    public void removerUsuarioPorId(String id) { usuarios.remove(id); }
    public Collection<Usuario> listarUsuarios() { return Collections.unmodifiableCollection(usuarios.values()); }

    public String gerarProximoIdEstacao() { return "E" + proximoIdEstacao++; }
    public Estacao buscarEstacaoPorId(String id) { return estacoes.get(id); }
    public void registrarEstacao(Estacao estacao) { estacoes.put(estacao.getId(), estacao); }

    public boolean contemBicicleta(String id) { return bicicletas.containsKey(id); }
    public Bicicleta buscarBicicletaPorId(String id) { return bicicletas.get(id); }
    public void registrarBicicleta(Bicicleta bicicleta) { bicicletas.put(bicicleta.getId(), bicicleta); }
    public void removerBicicletaPorId(String id) { bicicletas.remove(id); }

    public String gerarProximoIdAluguel() { return "A" + proximoIdAluguel++; }
    public Aluguel buscarAluguelPorId(String id) { return alugueis.get(id); }
    public void registrarAluguel(Aluguel aluguel) { alugueis.put(aluguel.getId(), aluguel); }
    public Collection<Aluguel> listarAlugueis() { return Collections.unmodifiableCollection(alugueis.values()); }

    public Plano buscarPlanoPorNome(String nome) { return planos.get(nome); }
    public void registrarPlano(Plano plano) { planos.put(plano.getNome(), plano); }
    public Collection<Plano> listarPlanos() { return Collections.unmodifiableCollection(planos.values()); }
}
