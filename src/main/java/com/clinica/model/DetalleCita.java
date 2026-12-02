package com.clinica.model;

import java.util.Optional;

public record DetalleCita(
        CitaVista cita,
        Paciente paciente,
        Optional<Consulta> ultimaConsulta,
        Optional<Pago> ultimoPago) {
}
