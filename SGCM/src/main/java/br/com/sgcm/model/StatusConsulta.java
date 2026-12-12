package br.com.sgcm.model;

/** Situação de uma consulta. */
public enum StatusConsulta {
    AGENDADA("Agendada"), REALIZADA("Realizada"), CANCELADA("Cancelada");

    private final String rotulo;
    StatusConsulta(String rotulo) { this.rotulo = rotulo; }
    @Override public String toString() { return rotulo; }
}
