package com.clinica.model;

public interface Imprimible {
    String imprimir();

    default String encabezadoFicha() {
        return "CLINICA CORAZON" + System.lineSeparator()
                + "----------------------------------------" + System.lineSeparator();
    }
}
