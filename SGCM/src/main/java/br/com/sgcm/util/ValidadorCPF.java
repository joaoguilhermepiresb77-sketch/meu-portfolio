package br.com.sgcm.util;

/** Valida CPF calculando os dois dígitos verificadores. */
public final class ValidadorCPF {

    private ValidadorCPF() { }

    public static boolean valido(String cpf) {
        String d = Formatador.somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) return false; // ex.: 111.111.111-11
        return digito(d, 9) == d.charAt(9) - '0' && digito(d, 10) == d.charAt(10) - '0';
    }

    private static int digito(String d, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (d.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
