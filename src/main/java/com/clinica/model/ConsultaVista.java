package com.clinica.model;

import java.time.LocalDate;

public record ConsultaVista(
        int idConsulta,
        int idCita,
        LocalDate fecha,
        int idPaciente,
        String paciente,
        String dniPaciente,
        String medico,
        String especialidad,
        String sintomas,
        String diagnostico,
        String tratamiento,
        String observaciones,
        Integer idReceta) {

    public boolean tieneReceta() {
        return idReceta != null;
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        return Buscable.contieneIgnorandoMayusculas(paciente, texto)
                || Buscable.contieneIgnorandoMayusculas(dniPaciente, texto)
                || Buscable.contieneIgnorandoMayusculas(medico, texto)
                || Buscable.contieneIgnorandoMayusculas(diagnostico, texto);
    }

    @Override
    public String toString() {
        return "#" + idConsulta + " · " + fecha + " · " + paciente + " · " + especialidad;
    }
}
