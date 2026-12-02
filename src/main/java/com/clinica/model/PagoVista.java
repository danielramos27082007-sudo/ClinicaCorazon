package com.clinica.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoVista(
        int idPago,
        int idCita,
        LocalDate fechaPago,
        BigDecimal monto,
        String metodo,
        String estado,
        int idPaciente,
        String paciente,
        String dniPaciente,
        String especialidad,
        LocalDate fechaCita) {

    public String codigo() {
        return String.format("PG-%04d", idPago);
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        return Buscable.contieneIgnorandoMayusculas(paciente, texto)
                || Buscable.contieneIgnorandoMayusculas(dniPaciente, texto)
                || Buscable.contieneIgnorandoMayusculas(codigo(), texto);
    }
}
