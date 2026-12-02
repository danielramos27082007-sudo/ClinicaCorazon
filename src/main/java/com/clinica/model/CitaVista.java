package com.clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record CitaVista(
        int idCita,
        LocalDate fecha,
        LocalTime hora,
        int idPaciente,
        String paciente,
        String pacienteCorto,
        String dniPaciente,
        int idMedico,
        String medico,
        String especialidad,
        String motivo,
        EstadoCita estado) {
    public static CitaVista desde(Cita cita) {
        Paciente p = cita.getPaciente();
        Medico m = cita.getMedico();
        return new CitaVista(cita.getId(), cita.getFecha(), cita.getHora(),
                p.getId(), p.getNombreCompleto(), p.getNombreCorto(), p.getDni(),
                m.getId(), m.getNombreCorto(),
                m.getEspecialidad() == null ? "" : m.getEspecialidad().getNombre(),
                cita.getMotivo(), cita.getEstado());
    }

    public boolean estaVencida() {
        return estado == EstadoCita.PENDIENTE && fecha.isBefore(LocalDate.now());
    }

    public String estadoMostrado() {
        return estaVencida() ? "Vencida" : estado.getValorBD();
    }
}
