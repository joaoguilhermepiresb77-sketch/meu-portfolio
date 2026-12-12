package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import br.com.sgcm.util.Validadores;

/** Atendente (recepcionista) da clínica. */
public class Atendente extends Pessoa {

    private String matricula;
    private Turno turno;

    public String getMatricula() { return matricula; }
    public Turno getTurno() { return turno; }

    public void setMatricula(String matricula) {
        if (Validadores.vazio(matricula)) throw new ValidacaoException("Informe a matrícula.");
        if (matricula.trim().length() > 20) throw new ValidacaoException("A matrícula deve ter no máximo 20 caracteres.");
        this.matricula = matricula.trim();
    }

    public void setTurno(Turno turno) {
        if (turno == null) throw new ValidacaoException("Selecione o turno.");
        this.turno = turno;
    }

    @Override public String getTipo() { return "Atendente"; }

    @Override
    public String getDescricaoResumida() {
        return getNome() + " - Atendente (" + turno + ")";
    }
}
