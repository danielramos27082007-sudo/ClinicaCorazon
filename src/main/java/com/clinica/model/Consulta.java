package com.clinica.model;

import java.time.LocalDate;

public class Consulta implements Entidad {
    private Integer id;
    private int idCita;
    private LocalDate fechaConsulta;
    private String sintomas;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;

    private String especialidad;
    private String medico;

    public Consulta() {
    }

    public Consulta(int idCita, String sintomas, String diagnostico, String tratamiento, String observaciones) {
        this.idCita = idCita;
        this.fechaConsulta = LocalDate.now();
        this.sintomas = limpiar(sintomas);
        setDiagnostico(diagnostico);
        this.tratamiento = limpiar(tratamiento);
        this.observaciones = limpiar(observaciones);
    }

    public Consulta(Integer id, int idCita, LocalDate fechaConsulta, String sintomas, String diagnostico,
            String tratamiento, String observaciones) {
        this.id = id;
        this.idCita = idCita;
        this.fechaConsulta = fechaConsulta;
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;
    }

    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public int getIdCita() {
        return idCita;
    }

    public LocalDate getFechaConsulta() {
        return fechaConsulta;
    }

    public String getSintomas() {
        return sintomas;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public final void setDiagnostico(String diagnostico) {
        if (diagnostico == null || diagnostico.isBlank()) {
            throw new IllegalArgumentException("El diagnostico es obligatorio.");
        }
        this.diagnostico = diagnostico.trim();
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }
}
