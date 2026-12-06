package br.ufal.ic.p2.bikeshare.core;

import br.ufal.ic.p2.bikeshare.exceptions.*;
import br.ufal.ic.p2.bikeshare.models.Usuario;
import java.util.Collection;

public class ValidadorUsuario {

    private static final String PADRAO_CPF = "^(\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{11})$";
    private static final String PADRAO_CNPJ = "^(\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}|\\d{14})$";
    private static final String PADRAO_CARTAO = "^[\\d-]+$";
    private static final String PADRAO_VALIDADE = "^(0[1-9]|1[0-2])/[0-9]{4}$";

    public static String validarNome(String nome) throws NomeNaoPodeSerNuloException {
        return ValidadorTexto.exigirNaoNulo(nome, NomeNaoPodeSerNuloException::new);
    }

    public static String validarEmail(String email, Collection<Usuario> usuarios, String idIgnorado)
            throws EmailNaoPodeSerNuloException, EmailInvalidoException, EmailJaCadastradoException {
        String limpo = ValidadorTexto.exigirNaoNulo(email, EmailNaoPodeSerNuloException::new);
        if (!limpo.contains("@")) {
            throw new EmailInvalidoException();
        }
        for (Usuario usuario : usuarios) {
            boolean mesmoUsuario = idIgnorado != null && usuario.getId().equals(idIgnorado);
            if (!mesmoUsuario && usuario.getEmail().equalsIgnoreCase(limpo)) {
                throw new EmailJaCadastradoException();
            }
        }
        return limpo;
    }

    public static String validarSenha(String senha) throws SenhaNaoPodeSerNulaException {
        ValidadorTexto.exigirNaoNulo(senha, SenhaNaoPodeSerNulaException::new);
        return senha;
    }

    public static void validarTipoEsperado(String tipo, String tipoEsperado) throws TipoInvalidoException {
        if (tipo == null || !tipo.equals(tipoEsperado)) {
            throw new TipoInvalidoException();
        }
    }

    public static String validarCpf(String cpf) throws CpfNaoPodeSerNuloException, CpfInvalidoException {
        String limpo = ValidadorTexto.exigirNaoNulo(cpf, CpfNaoPodeSerNuloException::new);
        if (!limpo.matches(PADRAO_CPF)) {
            throw new CpfInvalidoException();
        }
        return limpo;
    }

    public static String validarCnpj(String cnpj) throws CnpjNaoPodeSerNuloException, CnpjInvalidoException {
        String limpo = ValidadorTexto.exigirNaoNulo(cnpj, CnpjNaoPodeSerNuloException::new);
        if (!limpo.matches(PADRAO_CNPJ)) {
            throw new CnpjInvalidoException();
        }
        return limpo;
    }

    public static String validarRazaoSocial(String razaoSocial) throws RazaoSocialNaoPodeSerNulaException {
        return ValidadorTexto.exigirNaoNulo(razaoSocial, RazaoSocialNaoPodeSerNulaException::new);
    }

    public static String validarNumeroCartao(String numero)
            throws NumeroDoCartaoNaoPodeSerNuloException, NumeroDoCartaoInvalidoException {
        String limpo = ValidadorTexto.exigirNaoNulo(numero, NumeroDoCartaoNaoPodeSerNuloException::new);
        String apenasDigitos = limpo.replace("-", "");
        if (!limpo.matches(PADRAO_CARTAO) || apenasDigitos.length() < 4) {
            throw new NumeroDoCartaoInvalidoException();
        }
        return limpo;
    }

    public static String validarValidadeCartao(String validade)
            throws ValidadeDoCartaoNaoPodeSerNulaException, ValidadeDoCartaoInvalidaException {
        String limpo = ValidadorTexto.exigirNaoNulo(validade, ValidadeDoCartaoNaoPodeSerNulaException::new);
        if (!limpo.matches(PADRAO_VALIDADE)) {
            throw new ValidadeDoCartaoInvalidaException();
        }
        return limpo;
    }

    public static Double validarPlanoEMensalidade(String plano, String mensalidadeStr)
            throws PlanoInvalidoException, PlanoNaoPossuiMensalidadeException,
                   MensalidadeNaoPodeSerNulaException, MensalidadeDeveSerNumericaException,
                   MensalidadeDeveSerNaoNegativaException {
        String planoLimpo = ValidadorTexto.exigirNaoNulo(plano, PlanoInvalidoException::new);
        if (!"avulso".equals(planoLimpo) && !"assinante".equals(planoLimpo)) {
            throw new PlanoInvalidoException();
        }
        if ("avulso".equals(planoLimpo)) {
            if (mensalidadeStr != null && !mensalidadeStr.trim().isEmpty()) {
                throw new PlanoNaoPossuiMensalidadeException();
            }
            return null;
        }
        return ValidadorNumerico.converterDouble(
                mensalidadeStr,
                MensalidadeNaoPodeSerNulaException::new,
                MensalidadeDeveSerNumericaException::new,
                MensalidadeDeveSerNaoNegativaException::new,
                0.0,
                false
        );
    }
}
