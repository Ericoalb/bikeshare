package br.ufal.ic.p2.bikeshare.services;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.RepositorioSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorBicicleta;
import br.ufal.ic.p2.bikeshare.core.ValidadorEstacao;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.*;
import java.util.function.Supplier;

public class EstacaoService {

    private final Supplier<RepositorioSistema> repositorioSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;

    public EstacaoService(Supplier<RepositorioSistema> repositorioSupplier,
                          Supplier<ConfiguracaoSistema> configSupplier) {
        this.repositorioSupplier = repositorioSupplier;
        this.configSupplier = configSupplier;
    }

    public Estacao buscarEstacao(String estacaoId)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        return ValidadorBicicleta.validarEstacao(estacaoId, repositorioSupplier.get());
    }

    public Bicicleta buscarBicicleta(String bicicletaId)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException {
        String idLimpo = ValidadorBicicleta.validarBicicletaId(bicicletaId);
        Bicicleta bicicleta = repositorioSupplier.get().buscarBicicletaPorId(idLimpo);
        if (bicicleta == null) {
            throw new BicicletaNaoExisteException();
        }
        return bicicleta;
    }

    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        String nomeLimpo = ValidadorEstacao.validarNome(nome);
        String enderecoLimpo = ValidadorEstacao.validarEndereco(endereco);
        int cap = ValidadorEstacao.validarCapacidade(capacidade);

        RepositorioSistema repo = repositorioSupplier.get();
        String id = repo.gerarProximoIdEstacao();
        repo.registrarEstacao(new Estacao(id, nomeLimpo, enderecoLimpo, cap));
        return id;
    }

    public String getVagasDisponiveis(String estacaoId)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        return String.valueOf(buscarEstacao(estacaoId).getVagasDisponiveis());
    }

    public String getBicicletasDisponiveis(String estacaoId)
            throws IdentificacaoEstacaoNaoPodeSerNulaException, EstacaoNaoExisteException {
        Estacao estacao = buscarEstacao(estacaoId);
        RepositorioSistema repo = repositorioSupplier.get();
        ConfiguracaoSistema config = configSupplier.get();
        int disponiveis = 0;
        for (String bicicletaId : estacao.getBicicletasIds()) {
            Bicicleta bicicleta = repo.buscarBicicletaPorId(bicicletaId);
            if (bicicleta != null && bicicleta.isDisponivelParaUso(config)) {
                disponiveis++;
            }
        }
        return String.valueOf(disponiveis);
    }

    public void adicionarBicicletaConvencional(String estacaoId, String bicicletaId, String tipo)
            throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        Estacao estacao = buscarEstacao(estacaoId);
        String idLimpo = ValidadorBicicleta.validarBicicletaNova(bicicletaId, repo);
        if ("eletrica".equals(tipo)) throw new NivelBateriaNaoPodeSerNuloException();
        if (!"convencional".equals(tipo)) throw new TipoInvalidoException();
        BicicletaConvencional bicicleta = new BicicletaConvencional(idLimpo, estacao.getId());
        estacao.adicionarBicicleta(bicicleta.getId());
        repo.registrarBicicleta(bicicleta);
    }

    public void adicionarBicicletaEletrica(String estacaoId, String bicicletaId, String tipo, String bateriaStr)
            throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        Estacao estacao = buscarEstacao(estacaoId);
        String idLimpo = ValidadorBicicleta.validarBicicletaNova(bicicletaId, repo);
        if ("convencional".equals(tipo)) throw new BicicletaNaoPossuiBateriaException();
        if (!"eletrica".equals(tipo)) throw new TipoInvalidoException();
        int bateria = ValidadorBicicleta.validarNivelBateria(bateriaStr);
        BicicletaEletrica bicicleta = new BicicletaEletrica(idLimpo, estacao.getId(), bateria);
        estacao.adicionarBicicleta(bicicleta.getId());
        repo.registrarBicicleta(bicicleta);
    }

    public void removerBicicleta(String estacaoId, String bicicletaId) throws BikeshareException {
        Estacao estacao = buscarEstacao(estacaoId);
        Bicicleta bicicleta = buscarBicicleta(bicicletaId);
        if (!estacao.contemBicicleta(bicicleta.getId())) {
            throw new BicicletaNaoEstaNestaEstacaoException();
        }
        bicicleta.validarRemocao();
        estacao.removerBicicleta(bicicleta.getId());
        repositorioSupplier.get().removerBicicletaPorId(bicicleta.getId());
    }

    public String getAtributoBicicleta(String bicicletaId, String atributo)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException,
                   AtributoNaoExisteException, BicicletaNaoPossuiBateriaException {
        return buscarBicicleta(bicicletaId).getAtributo(atributo);
    }

    public String getEstadoBicicleta(String bicicletaId)
            throws IdentificacaoBicicletaNaoPodeSerNulaException, BicicletaNaoExisteException {
        return buscarBicicleta(bicicletaId).getEstado();
    }

    public void lancaDefeito(String bicicletaId, String descricao) throws BikeshareException {
        Bicicleta bicicleta = buscarBicicleta(bicicletaId);
        ValidadorTexto.exigirNaoNulo(descricao, DescricaoNaoPodeSerNulaException::new);
        bicicleta.lancarDefeito();
    }

    public void concluiManutencao(String bicicletaId) throws BikeshareException {
        buscarBicicleta(bicicletaId).concluirManutencao();
    }
}
