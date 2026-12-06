package br.ufal.ic.p2.bikeshare.services;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.RepositorioSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorPlano;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Plano;
import java.util.function.Supplier;

public class PlanoService {

    private final Supplier<RepositorioSistema> repoSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;

    public PlanoService(Supplier<RepositorioSistema> repoSupplier,
                        Supplier<ConfiguracaoSistema> configSupplier) {
        this.repoSupplier = repoSupplier;
        this.configSupplier = configSupplier;
    }

    public String criarPlano(String nome, String franquiaMinutos,
                             String valorMinutoExcedente, String mensalidade)
            throws BikeshareException {
        RepositorioSistema repositorio = repoSupplier.get();
        Plano plano = ValidadorPlano.validarECriarPlano(
                nome, franquiaMinutos, valorMinutoExcedente, mensalidade, repositorio.listarPlanos());
        repositorio.registrarPlano(plano);
        return plano.getNome();
    }

    public Plano buscarPlanoCustom(String nomePlano) {
        return repoSupplier.get().buscarPlanoPorNome(nomePlano);
    }

    public Plano resolverPlano(String nomePlano) throws BikeshareException {
        ConfiguracaoSistema config = configSupplier.get();
        if ("avulso".equals(nomePlano)) {
            return Plano.criarAvulso(config);
        }
        if ("assinante".equals(nomePlano)) {
            return Plano.criarAssinante(config);
        }
        Plano customizado = repoSupplier.get().buscarPlanoPorNome(nomePlano);
        if (customizado == null) {
            throw new PlanoInvalidoException();
        }
        return customizado;
    }
}
