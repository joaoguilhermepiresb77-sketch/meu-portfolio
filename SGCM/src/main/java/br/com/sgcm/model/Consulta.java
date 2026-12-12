package br.com.sgcm.model;

import br.com.sgcm.exception.ValidacaoException;
import java.time.LocalDateTime;

/** Consulta médica agendada entre um paciente e um médico. */
public class Consulta {

    private int id;
    private Medico medico;
    private Paciente paciente;
    private Atendente atendente; // quem agendou (pode ser null)
    private LocalDateTime dataHora;
    private StatusConsulta status = StatusConsulta.AGENDADA;
    private String observacoes = "";

    public int getId() { return id; }
    public Medico getMedico() { return medico; }
    public Paciente getPaciente() { return paciente; }
    public Atendente getAtendente() { return atendente; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusConsulta getStatus() { return status; }
    public String getObservacoes() { return observacoes; }

    public void setId(int id) { this.id = id; }

    public void setMedico(Medico medico) {
        if (medico == null) throw new ValidacaoException("Selecione o médico.");
        this.medico = medico;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) throw new ValidacaoException("Selecione o paciente.");
        this.paciente = paciente;
    }

    public void setAtendente(Atendente atendente) { this.atendente = atendente; }

    public void setDataHora(LocalDateTime dataHora) {
        if (dataHora == null) throw new ValidacaoException("Informe a data e a hora da consulta.");
        this.dataHora = dataHora;
    }

    public void setStatus(StatusConsulta status) {
        if (status == null) throw new ValidacaoException("Status inválido.");
        this.status = status;
    }

    public void setObservacoes(String observacoes) {
        String texto = observacoes == null ? "" : observacoes.trim();
        if (texto.length() > 255) throw new ValidacaoException("As observações devem ter no máximo 255 caracteres.");
        this.observacoes = texto;
    }
}
