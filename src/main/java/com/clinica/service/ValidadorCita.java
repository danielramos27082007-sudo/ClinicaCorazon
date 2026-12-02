package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.model.Cita;
import com.clinica.model.EstadoCita;
import com.clinica.util.Fechas;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ValidadorCita {
    public static final LocalTime HORA_APERTURA = LocalTime.of(7, 0);
    public static final LocalTime HORA_CIERRE = LocalTime.of(20, 0);

    private final CitaDAO citaDAO;

    public ValidadorCita(CitaDAO citaDAO) {
        this.citaDAO = citaDAO;
    }

    public List<String> validarNueva(Cita cita) {
        List<String> errores = new ArrayList<>();
        validarFechaHora(cita.getFecha(), cita.getHora(), errores);
        if (cita.getMotivo() == null) {
            errores.add("Escribe el motivo de la cita.");
        }
        if (errores.isEmpty()
                && citaDAO.existeCruce(cita.getMedico().getId(), cita.getFecha(), cita.getHora(), 0)) {
            errores.add("El medico ya tiene otra cita el " + Fechas.formato(cita.getFecha())
                    + " a las " + Fechas.hora(cita.getHora()) + ".");
        }
        return errores;
    }

    public List<String> validarReprogramacion(Cita actual, LocalDate fecha, LocalTime hora) {
        List<String> errores = new ArrayList<>();
        if (actual.getEstado() == EstadoCita.ATENDIDA) {
            errores.add("No se puede modificar una cita Atendida.");
            return errores;
        }
        if (actual.getEstado() == EstadoCita.CANCELADA) {
            errores.add("La cita esta Cancelada. Registra una cita nueva.");
            return errores;
        }
        validarFechaHora(fecha, hora, errores);
        if (fecha != null && hora != null && fecha.equals(actual.getFecha()) && hora.equals(actual.getHora())) {
            errores.add("Elige una fecha u hora distinta a la actual.");
        }
        if (errores.isEmpty() && citaDAO.existeCruce(actual.getMedico().getId(), fecha, hora, actual.getId())) {
            errores.add("El medico ya tiene otra cita en esa fecha y hora.");
        }
        return errores;
    }

    private void validarFechaHora(LocalDate fecha, LocalTime hora, List<String> errores) {
        if (fecha == null || hora == null) {
            errores.add("La fecha y la hora son obligatorias.");
            return;
        }
        if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            errores.add("La fecha y hora no pueden estar en el pasado.");
        }
        if (hora.isBefore(HORA_APERTURA) || !hora.isBefore(HORA_CIERRE)) {
            errores.add("La clinica atiende de 07:00 a 20:00.");
        }
    }
}
