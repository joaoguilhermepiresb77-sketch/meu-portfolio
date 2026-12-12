package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.util.Formatador;
import br.com.sgcm.util.ValidadorCPF;
import br.com.sgcm.util.Validadores;
import java.time.LocalDate;

public abstract class Pessoa {
    private int id; private String nome; private String cpf; private String telefone=""; private String email=""; private LocalDate dataNascimento;
    public int getId(){return id;} public String getNome(){return nome;} public String getCpf(){return cpf;}
    public String getTelefone(){return telefone;} public String getEmail(){return email;} public LocalDate getDataNascimento(){return dataNascimento;}
    public void setId(int id){this.id=id;}
    public void setNome(String nome){
        if(Validadores.vazio(nome)||nome.trim().length()<3)throw new ValidacaoException("O nome deve ter pelo menos 3 caracteres.");
        if(nome.trim().length()>120)throw new ValidacaoException("O nome deve ter no máximo 120 caracteres.");this.nome=nome.trim();
    }
    /** Valida CPF digitado pelo usuário. */
    public void setCpf(String cpf){
        String d=Formatador.somenteDigitos(cpf);if(d.isEmpty()){this.cpf=null;return;}
        if(!ValidadorCPF.valido(d))throw new ValidacaoException("CPF inválido.");this.cpf=d;
    }
    /** Preserva CPFs já existentes no banco, inclusive registros antigos de teste. */
    public void setCpfPersistido(String cpf){this.cpf=Formatador.somenteDigitos(cpf);if(this.cpf.isEmpty())this.cpf=null;}
    public void setTelefone(String telefone){
        String d=Formatador.somenteDigitos(telefone);
        if(!d.isEmpty()&&!Validadores.telefoneValido(d))throw new ValidacaoException("Telefone inválido. Informe DDD + número.");this.telefone=d;
    }
    public void setEmail(String email){
        if(Validadores.vazio(email)){this.email="";return;}
        if(!Validadores.emailValido(email.trim()))throw new ValidacaoException("E-mail inválido.");this.email=email.trim();
    }
    public void setDataNascimento(LocalDate data){
        if(data!=null&&data.isAfter(LocalDate.now()))throw new ValidacaoException("A data de nascimento não pode ser futura.");this.dataNascimento=data;
    }
    public abstract String getTipo(); public abstract String getDescricaoResumida();
    @Override public String toString(){return getDescricaoResumida();}
}
