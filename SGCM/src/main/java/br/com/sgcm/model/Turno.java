package br.com.sgcm.model;

/** Turno de trabalho do atendente. */
public enum Turno {
    MANHA("Manhã"), TARDE("Tarde"), NOITE("Noite");

    private final String rotulo;
    Turno(String rotulo) { this.rotulo = rotulo; }
    @Override public String toString() { return rotulo; }
}
