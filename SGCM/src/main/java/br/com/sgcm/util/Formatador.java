package br.com.sgcm.util;

import br.com.sgcm.exception.ValidacaoException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Conversões entre texto digitado na tela e tipos Java (e vice-versa). */
public final class Formatador {

    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatador() { }

    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    public static String cpf(String digitos) {
        if (digitos == null || digitos.length() != 11) return digitos == null ? "" : digitos;
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    public static String telefone(String digitos) {
        if (digitos == null) return "";
        if (digitos.length() == 11) {
            return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 7) + "-" + digitos.substring(7);
        }
        if (digitos.length() == 10) {
            return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 6) + "-" + digitos.substring(6);
        }
        return digitos;
    }

    public static String data(LocalDate data) {
        return data == null ? "" : data.format(DATA);
    }

    public static String hora(LocalDateTime dh) {
        return dh == null ? "" : dh.toLocalTime().format(HORA);
    }

    public static String dataHora(LocalDateTime dh) {
        return dh == null ? "" : dh.format(DATA_HORA);
    }

    public static LocalDate parseData(String texto) {
        if (somenteDigitos(texto).isEmpty()) throw new ValidacaoException("Informe a data.");
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida. Use o formato dd/mm/aaaa.");
        }
    }

    public static LocalTime parseHora(String texto) {
        if (somenteDigitos(texto).isEmpty()) throw new ValidacaoException("Informe a hora.");
        try {
            return LocalTime.parse(texto.trim(), HORA);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Hora inválida. Use o formato hh:mm.");
        }
    }
}
