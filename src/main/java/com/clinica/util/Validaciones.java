package com.clinica.util;

import java.time.LocalDate;
import java.util.List;

public final class Validaciones {
    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";

    private Validaciones() {
    }

    public static boolean esDni(String texto) {
        return texto != null && texto.trim().matches("\\d{8}");
    }

    public static boolean esTelefono(String texto) {
        return texto != null && texto.replaceAll("[\\s-]", "").matches("\\d{6,15}");
    }

    public static boolean esCorreo(String texto) {
        return texto != null && texto.trim().matches(REGEX_CORREO);
    }

    public static void obligatorio(String valor, String campo, int maximo, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add(campo + " es obligatorio.");
        } else if (valor.trim().length() > maximo) {
            errores.add(campo + " no puede superar " + maximo + " caracteres.");
        }
    }

    public static void longitudMaxima(String valor, String campo, int maximo, List<String> errores) {
        if (valor != null && valor.trim().length() > maximo) {
            errores.add(campo + " no puede superar " + maximo + " caracteres.");
        }
    }

    public static void dni(String valor, List<String> errores) {
        if (!esDni(valor)) {
            errores.add("El DNI debe tener exactamente 8 digitos numericos.");
        }
    }

    public static void telefonoOpcional(String valor, List<String> errores) {
        if (valor != null && !valor.isBlank() && !esTelefono(valor)) {
            errores.add("El telefono solo debe tener numeros (6 a 15 digitos).");
        }
    }

    public static void correoOpcional(String valor, List<String> errores) {
        if (valor != null && !valor.isBlank() && !esCorreo(valor)) {
            errores.add("El correo no tiene un formato valido (ejemplo: nombre@clinica.com).");
        }
    }

    public static LocalDate fechaNacimiento(String valor, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("La fecha de nacimiento es obligatoria.");
            return null;
        }
        try {
            LocalDate fecha = Fechas.leer(valor);
            if (fecha.isAfter(LocalDate.now())) {
                errores.add("La fecha de nacimiento no puede ser futura.");
            } else if (fecha.isBefore(LocalDate.now().minusYears(120))) {
                errores.add("La fecha de nacimiento no es razonable.");
            }
            return fecha;
        } catch (IllegalArgumentException e) {
            errores.add("Fecha de nacimiento: " + e.getMessage());
            return null;
        }
    }

    public static String unir(List<String> errores) {
        return "• " + String.join("\n• ", errores);
    }
}
