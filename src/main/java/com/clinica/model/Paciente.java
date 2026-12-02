package com.clinica.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Paciente extends Persona implements Buscable, Exportable {
    private Integer id;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String direccion;

    private final List<Cita> citas = new ArrayList<>();

    private HistoriaClinica historia;

    public Paciente() {
        super();
    }

    public Paciente(String dni, String nombres, String apellidos, LocalDate fechaNacimiento,
            String sexo, String telefono, String direccion) {
        super(nombres, apellidos, telefono);
        setDni(dni);
        setFechaNacimiento(fechaNacimiento);
        setSexo(sexo);
        setDireccion(direccion);
    }

    public Paciente(Integer id, String dni, String nombres, String apellidos, LocalDate fechaNacimiento,
            String sexo, String telefono, String direccion) {
        this(dni, nombres, apellidos, fechaNacimiento, sexo, telefono, direccion);
        this.id = id;
    }

    @Override
    public String getTipo() {
        return "Paciente";
    }

    @Override
    public String getResumen() {
        return "Paciente · DNI " + dni + " · " + getNombreCompleto();
    }

    @Override
    public String getDocumento() {
        return dni;
    }

    public HistoriaClinica abrirHistoria(Integer idHistoria, LocalDate fechaApertura, String grupoSanguineo,
            String alergias, String antecedentes) {
        this.historia = new HistoriaClinica(idHistoria, fechaApertura, grupoSanguineo, alergias, antecedentes);
        return historia;
    }

    public Optional<HistoriaClinica> getHistoria() {
        return Optional.ofNullable(historia);
    }

    public void agregarCita(Cita cita) {
        citas.add(cita);
    }

    public void limpiarCitas() {
        citas.clear();
    }

    public List<Cita> getCitas() {
        return Collections.unmodifiableList(citas);
    }

    public Optional<Cita> getUltimaCita() {
        return citas.isEmpty() ? Optional.empty() : Optional.of(citas.getLast());
    }

    public Optional<Cita> getPrimeraCita() {
        return citas.isEmpty() ? Optional.empty() : Optional.of(citas.getFirst());
    }

    public int getEdad() {
        return fechaNacimiento == null ? 0 : Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public String getDistrito() {
        if (direccion == null || !direccion.contains(",")) {
            return direccion == null ? "" : direccion;
        }
        return direccion.substring(direccion.lastIndexOf(',') + 1).trim();
    }

    public String getSexoTexto() {
        return "F".equals(sexo) ? "Femenino" : "M".equals(sexo) ? "Masculino" : "No indicado";
    }

    @Override
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        return Buscable.contieneIgnorandoMayusculas(dni, texto)
                || Buscable.contieneIgnorandoMayusculas(apellidos, texto)
                || Buscable.contieneIgnorandoMayusculas(getNombreCompleto(), texto);
    }

    @Override
    public String getCabeceraCSV() {
        return "IdPaciente,DNI,Nombres,Apellidos,FechaNacimiento,Edad,Sexo,Telefono,Direccion";
    }

    @Override
    public String aCSV() {
        return String.join(",",
                Exportable.csv(id), Exportable.csv(dni), Exportable.csv(nombres), Exportable.csv(apellidos),
                Exportable.csv(fechaNacimiento), Exportable.csv(getEdad()), Exportable.csv(sexo),
                Exportable.csv(telefono), Exportable.csv(direccion));
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public final void setFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public final void setSexo(String sexo) {
        if (sexo != null && !sexo.isBlank() && !sexo.equals("M") && !sexo.equals("F")) {
            throw new IllegalArgumentException("El sexo debe ser M o F.");
        }
        this.sexo = (sexo == null || sexo.isBlank()) ? null : sexo;
    }

    public String getDireccion() {
        return direccion;
    }

    public final void setDireccion(String direccion) {
        this.direccion = (direccion == null || direccion.isBlank()) ? null : direccion.trim();
    }

    @Override
    public String toString() {
        return apellidos + ", " + nombres + "  (DNI " + dni + ")";
    }
}
