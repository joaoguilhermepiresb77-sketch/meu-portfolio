package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.util.Validadores;

/** Médico da clínica. Herda os dados pessoais de {@link Pessoa}. */
public class Medico extends Pessoa {

    private String crm;
    private String especialidade;

    public String getCrm() { return crm; }
    public String getEspecialidade() { return especialidade; }

    public void setCrm(String crm) {
        if (Validadores.vazio(crm)) throw new ValidacaoException("Informe o CRM.");
        if (crm.trim().length() > 20) throw new ValidacaoException("O CRM deve ter no máximo 20 caracteres.");
        this.crm = crm.trim().toUpperCase();
    }

    public void setEspecialidade(String especialidade) {
        if (Validadores.vazio(especialidade)) throw new ValidacaoException("Informe a especialidade.");
        if (especialidade.trim().length() > 60) throw new ValidacaoException("A especialidade deve ter no máximo 60 caracteres.");
        this.especialidade = especialidade.trim();
    }

    @Override public String getTipo() { return "Médico"; }

    @Override
    public String getDescricaoResumida() {
        return "Dr(a). " + getNome() + " - " + especialidade;
    }
}
