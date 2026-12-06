package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorUsuario;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class UsuarioPessoaJuridica extends Usuario {
    private static final long serialVersionUID = 1L;

    private String cnpj;
    private String razaoSocial;

    public UsuarioPessoaJuridica(String id, String nome, String email, String senha, String cnpj,
                                 String razaoSocial, String plano, Double mensalidade)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, NomeNaoPodeSerNuloException,
                   EmailNaoPodeSerNuloException, EmailInvalidoException, SenhaNaoPodeSerNulaException,
                   TipoInvalidoException, MensalidadeDeveSerNaoNegativaException,
                   CnpjNaoPodeSerNuloException, CnpjInvalidoException, RazaoSocialNaoPodeSerNulaException {
        super(id, nome, email, senha, "pessoaJuridica", plano, mensalidade);
        this.cnpj = ValidadorUsuario.validarCnpj(cnpj);
        this.razaoSocial = ValidadorUsuario.validarRazaoSocial(razaoSocial);
    }

    public String getCnpj() { return cnpj; }
    public String getRazaoSocial() { return razaoSocial; }

    public void setCnpj(String cnpj) throws CnpjNaoPodeSerNuloException, CnpjInvalidoException {
        this.cnpj = ValidadorUsuario.validarCnpj(cnpj);
    }

    public void setRazaoSocial(String razaoSocial) throws RazaoSocialNaoPodeSerNulaException {
        this.razaoSocial = ValidadorUsuario.validarRazaoSocial(razaoSocial);
    }

    @Override
    protected String getAtributoEspecifico(String atributo)
            throws AtributoNaoExisteException, UsuarioNaoEhPessoaFisicaException {
        if ("cnpj".equals(atributo)) return cnpj;
        if ("razaoSocial".equals(atributo)) return razaoSocial;
        if ("cpf".equals(atributo)) throw new UsuarioNaoEhPessoaFisicaException();
        throw new AtributoNaoExisteException();
    }
}
