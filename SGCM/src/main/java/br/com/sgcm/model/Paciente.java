package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.util.Formatador;
import br.com.sgcm.util.Validadores;

/** Paciente da clínica. */
public class Paciente extends Pessoa {

    private String convenio = "Particular";
    private String endereco = "";

    public String getConvenio() { return convenio; }
    public String getEndereco() { return endereco; }

    public void setConvenio(String convenio) {
        if (Validadores.vazio(convenio)) {
            this.convenio = "Particular";
            return;
        }
        if (convenio.trim().length() > 60) throw new ValidacaoException("O convênio deve ter no máximo 60 caracteres.");
        this.convenio = convenio.trim();
    }

    public void setEndereco(String endereco) {
        if (endereco != null && endereco.trim().length() > 150) {
            throw new ValidacaoException("O endereço deve ter no máximo 150 caracteres.");
        }
        this.endereco = endereco == null ? "" : endereco.trim();
    }

    @Override public String getTipo() { return "Paciente"; }

    @Override
    public String getDescricaoResumida() {
        return getNome() + " (CPF " + Formatador.cpf(getCpf()) + ")";
    }
}
