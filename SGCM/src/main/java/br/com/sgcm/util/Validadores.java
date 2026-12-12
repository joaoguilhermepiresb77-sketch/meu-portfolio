package br.com.sgcm.util;

import java.util.regex.Pattern;

/** Validações genéricas reaproveitadas pelas classes de modelo. */
public final class Validadores {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validadores() { }

    public static boolean vazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email).matches();
    }

    /** Aceita apenas dígitos: 10 (fixo) ou 11 (celular) com DDD. */
    public static boolean telefoneValido(String digitos) {
        return digitos != null && digitos.matches("\\d{10,11}");
    }
}
