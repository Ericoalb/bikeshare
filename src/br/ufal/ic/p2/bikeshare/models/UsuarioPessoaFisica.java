package br.ufal.ic.p2.bikeshare.models;

import br.ufal.ic.p2.bikeshare.core.ValidadorUsuario;
import br.ufal.ic.p2.bikeshare.exceptions.*;

public class UsuarioPessoaFisica extends Usuario {
    private static final long serialVersionUID = 1L;

    private String cpf;

    public UsuarioPessoaFisica(String id, String nome, String email, String senha, String cpf,
                               String plano, Double mensalidade)
            throws IdentificacaoUsuarioNaoPodeSerNulaException, NomeNaoPodeSerNuloException,
                   EmailNaoPodeSerNuloException, EmailInvalidoException, SenhaNaoPodeSerNulaException,
                   TipoInvalidoException, MensalidadeDeveSerNaoNegativaException,
                   CpfNaoPodeSerNuloException, CpfInvalidoException {
        super(id, nome, email, senha, "pessoaFisica", plano, mensalidade);
        this.cpf = ValidadorUsuario.validarCpf(cpf);
    }

    public String getCpf() { return cpf; }

    public void setCpf(String cpf) throws CpfNaoPodeSerNuloException, CpfInvalidoException {
        this.cpf = ValidadorUsuario.validarCpf(cpf);
    }

    @Override
    protected String getAtributoEspecifico(String atributo)
            throws AtributoNaoExisteException, UsuarioNaoEhPessoaJuridicaException {
        if ("cpf".equals(atributo)) {
            return cpf;
        }
        if ("cnpj".equals(atributo) || "razaoSocial".equals(atributo)) {
            throw new UsuarioNaoEhPessoaJuridicaException();
        }
        throw new AtributoNaoExisteException();
    }
}
