package br.ufal.ic.p2.bikeshare.services;

import br.ufal.ic.p2.bikeshare.config.ConfiguracaoSistema;
import br.ufal.ic.p2.bikeshare.core.RepositorioSistema;
import br.ufal.ic.p2.bikeshare.core.ValidadorData;
import br.ufal.ic.p2.bikeshare.core.ValidadorTexto;
import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.function.Supplier;

public class AluguelService {

    private final Supplier<RepositorioSistema> repositorioSupplier;
    private final Supplier<ConfiguracaoSistema> configSupplier;
    private final UsuarioService usuarioService;
    private final EstacaoService estacaoService;
    private final PlanoService planoService;

    public AluguelService(Supplier<RepositorioSistema> repositorioSupplier,
                          Supplier<ConfiguracaoSistema> configSupplier,
                          UsuarioService usuarioService,
                          EstacaoService estacaoService,
                          PlanoService planoService) {
        this.repositorioSupplier = repositorioSupplier;
        this.configSupplier = configSupplier;
        this.usuarioService = usuarioService;
        this.estacaoService = estacaoService;
        this.planoService = planoService;
    }

    public Aluguel buscarAluguel(String aluguelId)
            throws IdentificacaoAluguelNaoPodeSerNulaException, AluguelNaoExisteException {
        String idLimpo = ValidadorTexto.exigirNaoNulo(
                aluguelId, IdentificacaoAluguelNaoPodeSerNulaException::new);
        Aluguel aluguel = repositorioSupplier.get().buscarAluguelPorId(idLimpo);
        if (aluguel == null) {
            throw new AluguelNaoExisteException();
        }
        return aluguel;
    }

    public String retirarBicicleta(String usuarioId, String estacaoId, String bicicletaId, String dataStr)
            throws BikeshareException {
        Usuario usuario = usuarioService.buscarUsuario(usuarioId);
        Estacao estacao = estacaoService.buscarEstacao(estacaoId);
        Bicicleta bicicleta = estacaoService.buscarBicicleta(bicicletaId);
        LocalDateTime dataInicio = ValidadorData.validarEConverter(dataStr);
        validarPreCondicoesRetirada(usuario, estacao, bicicleta);
        return registrarNovaRetirada(usuario, estacao, bicicleta, dataInicio);
    }

    private void validarPreCondicoesRetirada(Usuario usuario, Estacao estacao, Bicicleta bicicleta)
            throws BikeshareException {
        usuario.validarAptoParaAluguel();
        if (!estacao.contemBicicleta(bicicleta.getId())) {
            throw new BicicletaNaoEstaNestaEstacaoException();
        }
        bicicleta.validarDisponibilidadeParaRetirada(configSupplier.get());
        usuario.validarMetodoPagamentoParaRetirada();
    }

    private String registrarNovaRetirada(Usuario usuario, Estacao estacao, Bicicleta bicicleta,
                                         LocalDateTime dataInicio) throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        String aluguelId = repo.gerarProximoIdAluguel();
        Aluguel aluguel = new Aluguel(
                aluguelId, usuario.getId(), bicicleta.getId(), estacao.getId(), dataInicio);
        repo.registrarAluguel(aluguel);
        estacao.removerBicicleta(bicicleta.getId());
        bicicleta.marcarEmUso();
        usuario.iniciarAluguel(aluguelId);
        return aluguelId;
    }

    public void devolverBicicleta(String aluguelId, String estacaoId, String dataStr)
            throws BikeshareException {
        Aluguel aluguel = buscarAluguel(aluguelId);
        Estacao estacaoDestino = estacaoService.buscarEstacao(estacaoId);
        LocalDateTime dataDevolucao = ValidadorData.validarEConverter(dataStr);
        validarCondicoesDevolucao(aluguel, estacaoDestino, dataDevolucao);
        concluirDevolucao(aluguel, estacaoDestino, dataDevolucao);
    }

    private void validarCondicoesDevolucao(Aluguel aluguel, Estacao estacaoDestino, LocalDateTime dataDevolucao)
            throws AluguelNaoEstaEmAndamentoException, DataDeDevolucaoAnteriorADataDeRetiradaException,
                   EstacaoCheiaException {
        if (!aluguel.isEmAndamento()) throw new AluguelNaoEstaEmAndamentoException();
        if (dataDevolucao.isBefore(aluguel.getDataInicio())) {
            throw new DataDeDevolucaoAnteriorADataDeRetiradaException();
        }
        if (estacaoDestino.getVagasDisponiveis() <= 0) throw new EstacaoCheiaException();
    }

    private void concluirDevolucao(Aluguel aluguel, Estacao estacaoDestino, LocalDateTime dataDevolucao)
            throws BikeshareException {
        RepositorioSistema repo = repositorioSupplier.get();
        ConfiguracaoSistema config = configSupplier.get();
        Usuario usuario = repo.buscarUsuarioPorId(aluguel.getUsuarioId());
        Bicicleta bicicleta = repo.buscarBicicletaPorId(aluguel.getBicicletaId());
        long minutos = Duration.between(aluguel.getDataInicio(), dataDevolucao).toMinutes();

        if (minutos > config.getTempoMaximoAluguelMinutos()) {
            processarExpiracao(aluguel, usuario, bicicleta, estacaoDestino, dataDevolucao, config);
            return;
        }
        if (minutos <= config.getCarenciaMinutos()
                && estacaoDestino.getId().equals(aluguel.getEstacaoOrigemId())) {
            processarCancelamento(aluguel, usuario, bicicleta, estacaoDestino, dataDevolucao);
            return;
        }
        finalizarComCobranca(aluguel, usuario, bicicleta, estacaoDestino, dataDevolucao, minutos, config);
    }

    private void processarExpiracao(Aluguel aluguel, Usuario usuario, Bicicleta bicicleta,
                                    Estacao estacaoDestino, LocalDateTime dataDevolucao,
                                    ConfiguracaoSistema config) throws BikeshareException {
        aluguel.expirar(estacaoDestino.getId(), dataDevolucao);
        bicicleta.enviarParaManutencao(estacaoDestino.getId());
        estacaoDestino.adicionarBicicleta(bicicleta.getId());
        usuario.adicionarPenalidade(new PenalidadeAtraso(config.getMultaExpiracao()));
        usuario.finalizarAluguel();
    }

    private void processarCancelamento(Aluguel aluguel, Usuario usuario, Bicicleta bicicleta,
                                       Estacao estacaoDestino, LocalDateTime dataDevolucao)
            throws BikeshareException {
        aluguel.cancelar(estacaoDestino.getId(), dataDevolucao);
        bicicleta.devolverParaEstacao(estacaoDestino.getId());
        estacaoDestino.adicionarBicicleta(bicicleta.getId());
        usuario.finalizarAluguel();
    }

    private void finalizarComCobranca(Aluguel aluguel, Usuario usuario, Bicicleta bicicleta,
                                      Estacao estacaoDestino, LocalDateTime dataDevolucao,
                                      long minutos, ConfiguracaoSistema config) throws BikeshareException {
        Plano plano = planoService.resolverPlanoTarifacao(usuario.getPlano());
        double total = plano.calcularValorBase(minutos)
                + bicicleta.calcularTarifaAdicional(minutos, config);
        usuario.debitarParaAluguel(total);
        aluguel.finalizar(estacaoDestino.getId(), dataDevolucao, total);
        bicicleta.devolverParaEstacao(estacaoDestino.getId());
        estacaoDestino.adicionarBicicleta(bicicleta.getId());
        usuario.finalizarAluguel();
    }

    public String getAtributoAluguel(String aluguelId, String atributo)
            throws IdentificacaoAluguelNaoPodeSerNulaException, AluguelNaoExisteException,
                   AtributoNaoExisteException, AluguelAindaEstaEmAndamentoException {
        return buscarAluguel(aluguelId).getAtributo(atributo);
    }

    public String getHistoricoAlugueis(String usuarioId)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        return getHistoricoAlugueis(usuarioId, "quantidade");
    }

    public String getHistoricoAlugueis(String usuarioId, String atributo)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, UsuarioNaoExisteException,
                   AtributoNaoExisteException {
        Usuario usuario = usuarioService.buscarUsuario(usuarioId);
        String atributoLimpo = ValidadorTexto.exigirNaoNulo(atributo, AtributoNaoExisteException::new);
        if ("quantidade".equals(atributoLimpo)) {
            return String.valueOf(contarAlugueisUsuario(usuario.getId()));
        }
        if ("totalGasto".equals(atributoLimpo)) {
            return String.format(Locale.GERMAN, "%.2f", somarGastosUsuario(usuario.getId()));
        }
        throw new AtributoNaoExisteException();
    }

    private int contarAlugueisUsuario(String usuarioId) {
        int count = 0;
        for (Aluguel aluguel : repositorioSupplier.get().listarAlugueis()) {
            if (aluguel.getUsuarioId().equals(usuarioId)) count++;
        }
        return count;
    }

    private double somarGastosUsuario(String usuarioId) {
        double total = 0.0;
        for (Aluguel aluguel : repositorioSupplier.get().listarAlugueis()) {
            if (aluguel.getUsuarioId().equals(usuarioId) && aluguel.getValorCobrado() != null) {
                total += aluguel.getValorCobrado();
            }
        }
        return total;
    }

    public String getTotalFaturado(String dataInicial, String dataFinal)
            throws DataNaoPodeSerNulaException, DataInvalidaException,
                   DataFinalAnteriorADataInicialException {
        LocalDate dataIni = ValidadorData.validarEConverterDataApenas(dataInicial);
        LocalDate dataFim = ValidadorData.validarEConverterDataApenas(dataFinal);
        if (dataFim.isBefore(dataIni)) throw new DataFinalAnteriorADataInicialException();
        double total = 0.0;
        for (Aluguel aluguel : repositorioSupplier.get().listarAlugueis()) {
            if (aluguel.getDataFim() != null && aluguel.getValorCobrado() != null) {
                LocalDate devolucao = aluguel.getDataFim().toLocalDate();
                if (!devolucao.isBefore(dataIni) && !devolucao.isAfter(dataFim)) {
                    total += aluguel.getValorCobrado();
                }
            }
        }
        return String.format(Locale.GERMAN, "%.2f", total);
    }
}
