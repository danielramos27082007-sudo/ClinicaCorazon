package com.clinica.model;

import java.util.Set;

public enum RolUsuario {
    ADMINISTRADOR("Administrador", "Administrador", Set.of("PANEL", "CITAS", "PACIENTES", "MEDICOS", "HISTORIAS",
            "CONSULTAS", "RECETAS", "MEDICAMENTOS", "PAGOS", "ESPECIALIDADES")),
    RECEPCION("Recepcion", "Recepción", Set.of("PANEL", "CITAS", "PACIENTES", "MEDICOS", "PAGOS",
            "ESPECIALIDADES")),
    MEDICO("Medico", "Médico", Set.of("PANEL", "CITAS", "PACIENTES", "MEDICOS", "HISTORIAS", "CONSULTAS",
            "RECETAS", "MEDICAMENTOS"));

    private final String valorBD;
    private final String texto;
    private final Set<String> modulos;

    RolUsuario(String valorBD, String texto, Set<String> modulos) {
        this.valorBD = valorBD;
        this.texto = texto;
        this.modulos = modulos;
    }

    public static RolUsuario desdeBD(String valor) {
        for (RolUsuario r : values()) {
            if (r.valorBD.equalsIgnoreCase(valor == null ? "" : valor.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + valor);
    }

    public boolean puedeVer(String modulo) {
        return modulos.contains(modulo);
    }

    public String getValorBD() {
        return valorBD;
    }

    @Override
    public String toString() {
        return texto;
    }
}
