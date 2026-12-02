package com.clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Cita implements Entidad {
    private Integer id;
    private Paciente paciente;
    private Medico medico;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivo;
    private EstadoCita estado = EstadoCita.PENDIENTE;

    public Cita() {
    }

    public Cita(Paciente paciente, Medico medico, LocalDate fecha, LocalTime hora, String motivo) {
        setPaciente(paciente);
        setMedico(medico);
        setFecha(fecha);
        setHora(hora);
        setMotivo(motivo);
    }

    public Cita(Integer id, Paciente paciente, Medico medico, LocalDate fecha, LocalTime hora,
            String motivo, EstadoCita estado) {
        this(paciente, medico, fecha, hora, motivo);
        this.id = id;
        this.estado = estado;
    }

    public boolean esModificable() {
        return estado == EstadoCita.PENDIENTE;
    }

    public boolean estaVencida() {
        return estado == EstadoCita.PENDIENTE && fecha != null && fecha.isBefore(LocalDate.now());
    }

    public String getCodigo() {
        return id == null ? "Nueva" : "#" + id;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public final void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("La cita debe tener un paciente.");
        }
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public final void setMedico(Medico medico) {
        if (medico == null) {
            throw new IllegalArgumentException("La cita debe tener un medico.");
        }
        this.medico = medico;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public final void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la cita es obligatoria.");
        }
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public final void setHora(LocalTime hora) {
        if (hora == null) {
            throw new IllegalArgumentException("La hora de la cita es obligatoria.");
        }
        this.hora = hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public final void setMotivo(String motivo) {
        if (motivo != null && motivo.length() > 200) {
            throw new IllegalArgumentException("El motivo no puede superar 200 caracteres.");
        }
        this.motivo = (motivo == null || motivo.isBlank()) ? null : motivo.trim();
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado == null ? EstadoCita.PENDIENTE : estado;
    }
}
