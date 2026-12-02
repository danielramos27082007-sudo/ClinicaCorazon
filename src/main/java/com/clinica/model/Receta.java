package com.clinica.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Receta implements Entidad, Buscable, Imprimible {
    private Integer id;
    private int idConsulta;
    private LocalDate fechaEmision;
    private String indicaciones;
    private final List<DetalleReceta> detalles = new ArrayList<>();

    private int idPaciente;
    private String paciente;
    private String dniPaciente;
    private String medico;
    private String especialidad;
    private String diagnostico;
    private int cantidadMedicamentos;

    public Receta() {
    }

    public Receta(int idConsulta, String indicaciones) {
        this.idConsulta = idConsulta;
        this.fechaEmision = LocalDate.now();
        setIndicaciones(indicaciones);
    }

    public Receta(Integer id, int idConsulta, LocalDate fechaEmision, String indicaciones) {
        this.id = id;
        this.idConsulta = idConsulta;
        this.fechaEmision = fechaEmision;
        this.indicaciones = indicaciones;
    }

    public void agregarDetalle(DetalleReceta detalle) {
        detalles.add(detalle);
        cantidadMedicamentos = detalles.size();
    }

    public List<DetalleReceta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public boolean contieneMedicamento(int idMedicamento) {
        for (DetalleReceta d : detalles) {
            if (d.getMedicamento().getId() == idMedicamento) {
                return true;
            }
        }
        return false;
    }

    public String getCodigo() {
        return id == null ? "Nueva" : String.format("RX-%04d", id);
    }

    @Override
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        return Buscable.contieneIgnorandoMayusculas(paciente, texto)
                || Buscable.contieneIgnorandoMayusculas(dniPaciente, texto)
                || Buscable.contieneIgnorandoMayusculas(medico, texto)
                || Buscable.contieneIgnorandoMayusculas(getCodigo(), texto);
    }

    @Override
    public String imprimir() {
        String n = System.lineSeparator();
        StringBuilder sb = new StringBuilder(encabezadoFicha());
        sb.append("RECETA MEDICA ").append(getCodigo()).append(n).append(n);
        sb.append("Fecha        : ").append(fechaEmision).append(n);
        sb.append("Paciente     : ").append(paciente).append("  (DNI ").append(dniPaciente).append(")").append(n);
        sb.append("Medico       : Dr(a). ").append(medico).append(n);
        sb.append("Especialidad : ").append(especialidad).append(n);
        sb.append("Diagnostico  : ").append(diagnostico == null ? "-" : diagnostico).append(n).append(n);
        sb.append("MEDICAMENTOS").append(n);
        int i = 1;
        for (DetalleReceta d : detalles) {
            sb.append(i++).append(". ").append(d.getMedicamento().getNombre()).append(" ")
                    .append(d.getMedicamento().getPresentacion() == null ? "" : d.getMedicamento().getPresentacion())
                    .append(n);
            sb.append("   Dosis: ").append(d.getDosis())
                    .append(" | Frecuencia: ").append(d.getFrecuencia() == null ? "-" : d.getFrecuencia())
                    .append(" | Duracion: ").append(d.getDuracion() == null ? "-" : d.getDuracion()).append(n);
        }
        if (detalles.isEmpty()) {
            sb.append("(sin medicamentos)").append(n);
        }
        sb.append(n).append("Indicaciones: ").append(indicaciones == null ? "-" : indicaciones).append(n);
        return sb.toString();
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public final void setIndicaciones(String indicaciones) {
        if (indicaciones != null && indicaciones.trim().length() > 500) {
            throw new IllegalArgumentException("Las indicaciones no pueden superar 500 caracteres.");
        }
        this.indicaciones = indicaciones == null || indicaciones.isBlank() ? null : indicaciones.trim();
    }

    public void datosConsulta(int idPaciente, String paciente, String dniPaciente, String medico, String especialidad,
            String diagnostico, int cantidadMedicamentos) {
        this.idPaciente = idPaciente;
        this.paciente = paciente;
        this.dniPaciente = dniPaciente;
        this.medico = medico;
        this.especialidad = especialidad;
        this.diagnostico = diagnostico;
        this.cantidadMedicamentos = cantidadMedicamentos;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getDniPaciente() {
        return dniPaciente;
    }

    public String getMedico() {
        return medico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public int getCantidadMedicamentos() {
        return cantidadMedicamentos;
    }
}
