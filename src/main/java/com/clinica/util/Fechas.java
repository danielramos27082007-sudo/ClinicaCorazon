package com.clinica.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Fechas {
    public static final Locale ES_PE = Locale.of("es", "PE");

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter CORTA = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter LARGA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' uuuu", ES_PE);

    private Fechas() {
    }

    public static String formato(LocalDate fecha) {
        return fecha == null ? "-" : fecha.format(FECHA);
    }

    public static String corta(LocalDate fecha) {
        return fecha == null ? "-" : fecha.format(CORTA);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "-" : hora.format(HORA);
    }

    public static String larga(LocalDate fecha) {
        String texto = fecha.format(LARGA);
        return texto.substring(0, 1).toUpperCase(ES_PE) + texto.substring(1);
    }

    public static LocalDate leer(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FECHA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Fecha no valida. Usa el formato dd/mm/aaaa.");
        }
    }

    public static LocalDate leerOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : leer(texto);
    }
}
