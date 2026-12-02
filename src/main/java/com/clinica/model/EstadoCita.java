package com.clinica.model;

public enum EstadoCita {
    PENDIENTE("Pendiente"),
    ATENDIDA("Atendida"),
    CANCELADA("Cancelada");

    private final String valorBD;

    EstadoCita(String valorBD) {
        this.valorBD = valorBD;
    }

    public String getValorBD() {
        return valorBD;
    }

    public static EstadoCita desdeBD(String valor) {
        for (EstadoCita estado : values()) {
            if (estado.valorBD.equalsIgnoreCase(valor)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de cita desconocido: " + valor);
    }

    @Override
    public String toString() {
        return valorBD;
    }
}
