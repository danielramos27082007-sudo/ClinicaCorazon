package com.clinica.model;

public abstract class Persona implements Entidad {
    protected String dni;
    protected String nombres;
    protected String apellidos;
    protected String telefono;

    protected Persona() {
    }

    protected Persona(String nombres, String apellidos, String telefono) {
        setNombres(nombres);
        setApellidos(apellidos);
        setTelefono(telefono);
    }

    public abstract String getTipo();

    public abstract String getResumen();

    public abstract String getDocumento();

    public String getNombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }

    public String getNombreCorto() {
        return primeraPalabra(nombres) + " " + primeraPalabra(apellidos);
    }

    public String getIniciales() {
        String n = primeraPalabra(nombres);
        String a = primeraPalabra(apellidos);
        return ((n.isEmpty() ? "" : n.substring(0, 1)) + (a.isEmpty() ? "" : a.substring(0, 1))).toUpperCase();
    }

    protected static String primeraPalabra(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        return texto.trim().split("\\s+")[0];
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 digitos numericos.");
        }
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) {
            throw new IllegalArgumentException("Los nombres son obligatorios.");
        }
        this.nombres = nombres.trim();
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios.");
        }
        this.apellidos = apellidos.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String limpio = telefono == null ? "" : telefono.replaceAll("[\\s-]", "");
        if (!limpio.isEmpty() && !limpio.matches("\\d{6,15}")) {
            throw new IllegalArgumentException("El telefono solo debe tener numeros (6 a 15 digitos).");
        }
        this.telefono = limpio.isEmpty() ? null : limpio;
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
