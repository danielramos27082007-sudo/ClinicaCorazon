package com.clinica.model;

public interface Buscable {
    boolean coincideCon(String texto);

    static boolean contieneIgnorandoMayusculas(String valor, String texto) {
        if (valor == null || texto == null) {
            return false;
        }
        return valor.toLowerCase().contains(texto.toLowerCase().trim());
    }
}
