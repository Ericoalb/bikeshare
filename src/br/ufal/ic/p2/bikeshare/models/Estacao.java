package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Estacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nome;
    private String endereco;
    private int capacidade;
    private final List<String> bicicletasIds = new ArrayList<>();

    public Estacao(String id, String nome, String endereco, int capacidade)
            throws EstacaoIdNulaException, NomeNaoPodeSerNuloException,
                   EnderecoNuloException, CapacidadeNaoPositivaException {
        this.id = ValidadorTexto.exigirNaoNulo(id, EstacaoIdNulaException::new);
        setNome(nome);
        setEndereco(endereco);
        setCapacidade(capacidade);
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public int getCapacidade() { return capacidade; }

    public void setNome(String nome) throws NomeNaoPodeSerNuloException {
        this.nome = ValidadorTexto.exigirNaoNulo(nome, NomeNaoPodeSerNuloException::new);
    }

    public void setEndereco(String endereco) throws EnderecoNuloException {
        this.endereco = ValidadorTexto.exigirNaoNulo(endereco, EnderecoNuloException::new);
    }

    public void setCapacidade(int capacidade) throws CapacidadeNaoPositivaException {
        if (capacidade <= 0 || capacidade < bicicletasIds.size()) {
            throw new CapacidadeNaoPositivaException();
        }
        this.capacidade = capacidade;
    }

    public List<String> getBicicletasIds() {
        return Collections.unmodifiableList(bicicletasIds);
    }

    public boolean contemBicicleta(String bicicletaId) {
        return bicicletasIds.contains(bicicletaId);
    }

    public void adicionarBicicleta(String bicicletaId)
            throws BicicletaIdNulaException, BicicletaJaExisteException,
                   EstacaoSemVagasException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                bicicletaId, BicicletaIdNulaException::new);
        if (bicicletasIds.contains(idLimpo)) {
            throw new BicicletaJaExisteException();
        }
        if (getVagasDisponiveis() <= 0) {
            throw new EstacaoSemVagasException();
        }
        bicicletasIds.add(idLimpo);
    }

    public void removerBicicleta(String bicicletaId) {
        bicicletasIds.remove(bicicletaId);
    }

    public int getVagasDisponiveis() {
        return capacidade - bicicletasIds.size();
    }
}
