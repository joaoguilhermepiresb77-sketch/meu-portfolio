package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.util.Validadores;

/** Usuario que acessa o sistema. */
public class Usuario {
    private int id;
    private String nome;
    private String login;
    private String senhaHash;
    private Perfil perfil = Perfil.ATENDENTE;
    private Integer idAtendente;
    private boolean ativo = true;

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getLogin() { return login; }
    public String getSenhaHash() { return senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public Integer getIdAtendente() { return idAtendente; }
    public boolean isAtivo() { return ativo; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) {
        if (Validadores.vazio(nome)) throw new ValidacaoException("Informe o nome do usuario.");
        if (nome.trim().length() > 120) throw new ValidacaoException("Nome do usuario muito longo.");
        this.nome = nome.trim();
    }
    public void setLogin(String login) {
        if (Validadores.vazio(login) || login.trim().length() < 4 || login.trim().length() > 60
                || login.trim().matches(".*\\s.*")) {
            throw new ValidacaoException("O usuario deve ter de 4 a 60 caracteres, sem espacos.");
        }
        this.login = login.trim();
    }
    public void setSenhaHash(String senhaHash) {
        if (Validadores.vazio(senhaHash)) throw new ValidacaoException("Senha invalida.");
        this.senhaHash = senhaHash;
    }
    public void setPerfil(Perfil perfil) {
        if (perfil == null) throw new ValidacaoException("Selecione o perfil.");
        this.perfil = perfil;
    }
    public void setIdAtendente(Integer idAtendente) { this.idAtendente = idAtendente; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
