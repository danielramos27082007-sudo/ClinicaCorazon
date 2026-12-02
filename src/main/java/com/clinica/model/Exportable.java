package com.clinica.model;

import java.util.Collection;

public interface Exportable {
    String getCabeceraCSV();

    String aCSV();

    static String csv(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString().replace("\"", "\"\"");
        return texto.contains(",") || texto.contains("\"") ? "\"" + texto + "\"" : texto;
    }

    static <T extends Exportable> String exportar(Collection<T> elementos) {
        StringBuilder sb = new StringBuilder();
        boolean primero = true;
        for (T elemento : elementos) {
            if (primero) {
                sb.append(elemento.getCabeceraCSV()).append(System.lineSeparator());
                primero = false;
            }
            sb.append(elemento.aCSV()).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
