package br.com.sgcm.model;

/** Perfis de acesso do sistema. */
public enum Perfil {
    ADMIN("Administrador"), ATENDENTE("Atendente");

    private final String rotulo;
    Perfil(String rotulo) { this.rotulo = rotulo; }
    @Override public String toString() { return rotulo; }
}
