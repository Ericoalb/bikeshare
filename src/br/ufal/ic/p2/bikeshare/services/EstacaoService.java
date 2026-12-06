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

    private final Supplier<RepositorioSistema> repoSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;

    public EstacaoService(Supplier<RepositorioSistema> repoSupplier,
                          Supplier<ConfiguracaoSistema> configSupplier) {
        this.repoSupplier = repoSupplier;
        this.configSupplier = configSupplier;
    }

    public Estacao buscarEstacao(String estacaoId)
            throws EstacaoIdNulaException, EstacaoNaoExisteException {
        return ValidadorBicicleta.validarEstacao(estacaoId, repoSupplier.get());
    }

    public Bicicleta buscarBicicleta(String bicicletaId)
            throws BicicletaIdNulaException, BicicletaNaoExisteException {
        String idLimpo = ValidadorBicicleta.validarBicicletaId(bicicletaId);
        Bicicleta bicicleta = repoSupplier.get().buscarBicicletaPorId(idLimpo);
        if (bicicleta == null) {
            throw new BicicletaNaoExisteException();
        }
        return bicicleta;
    }

    public String criarEstacao(String nome, String endereco, String capacidade) throws BikeshareException {
        String nomeLimpo = ValidadorEstacao.validarNome(nome);
        String enderecoLimpo = ValidadorEstacao.validarEndereco(endereco);
        int cap = ValidadorEstacao.validarCapacidade(capacidade);

        RepositorioSistema repo = repoSupplier.get();
        String id = repo.gerarProximoIdEstacao();
        repo.registrarEstacao(new Estacao(id, nomeLimpo, enderecoLimpo, cap));
        return id;
    }

    public String getVagasDisponiveis(String estacaoId)
            throws EstacaoIdNulaException, EstacaoNaoExisteException {
        return String.valueOf(buscarEstacao(estacaoId).getVagasDisponiveis());
    }

    public String getBicicletasDisponiveis(String estacaoId)
            throws EstacaoIdNulaException, EstacaoNaoExisteException {
        Estacao estacao = buscarEstacao(estacaoId);
        RepositorioSistema repo = repoSupplier.get();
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

    public void adicionarConvencional(String estacaoId, String bicicletaId, String tipo)
            throws BikeshareException {
        RepositorioSistema repo = repoSupplier.get();
        Estacao estacao = buscarEstacao(estacaoId);
        String idLimpo = ValidadorBicicleta.validarBicicletaNova(bicicletaId, repo);
        if ("eletrica".equals(tipo)) throw new BateriaNulaException();
        if (!"convencional".equals(tipo)) throw new TipoInvalidoException();
        BicicletaConvencional bicicleta = new BicicletaConvencional(idLimpo, estacao.getId());
        estacao.adicionarBicicleta(bicicleta.getId());
        repo.registrarBicicleta(bicicleta);
    }

    public void adicionarEletrica(String estacaoId, String bicicletaId, String tipo, String bateriaStr)
            throws BikeshareException {
        RepositorioSistema repo = repoSupplier.get();
        Estacao estacao = buscarEstacao(estacaoId);
        String idLimpo = ValidadorBicicleta.validarBicicletaNova(bicicletaId, repo);
        if ("convencional".equals(tipo)) throw new BicicletaSemBateriaException();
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
            throw new BicicletaForaDaEstacaoException();
        }
        bicicleta.validarRemocao();
        estacao.removerBicicleta(bicicleta.getId());
        repoSupplier.get().removerBicicletaPorId(bicicleta.getId());
    }

    public String getAtributoBicicleta(String bicicletaId, String atributo)
            throws BicicletaIdNulaException, BicicletaNaoExisteException,
                   AtributoNaoExisteException, BicicletaSemBateriaException {
        return buscarBicicleta(bicicletaId).getAtributo(atributo);
    }

    public String getEstadoBicicleta(String bicicletaId)
            throws BicicletaIdNulaException, BicicletaNaoExisteException {
        return buscarBicicleta(bicicletaId).getEstado();
    }

    public void lancaDefeito(String bicicletaId, String descricao) throws BikeshareException {
        Bicicleta bicicleta = buscarBicicleta(bicicletaId);
        ValidadorTexto.exigirNaoNulo(descricao, DescricaoNulaException::new);
        bicicleta.lancarDefeito();
    }

    public void concluiManutencao(String bicicletaId) throws BikeshareException {
        buscarBicicleta(bicicletaId).concluirManutencao();
    }
}
