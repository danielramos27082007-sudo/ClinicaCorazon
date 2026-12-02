package com.clinica.model;

public class Usuario implements Entidad {
    private Integer id;
    private String nombreUsuario;
    private String nombreCompleto;
    private RolUsuario rol;
    private boolean activo;
    private String claveHash;

    public Usuario() {
    }

    public Usuario(Integer id, String nombreUsuario, String nombreCompleto, RolUsuario rol, boolean activo,
            String claveHash) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = activo;
        this.claveHash = claveHash;
    }

    public boolean puedeVer(String modulo) {
        return rol.puedeVer(modulo);
    }

    public String getIniciales() {
        String[] partes = nombreCompleto == null ? new String[0] : nombreCompleto.trim().split("\\s+");
        String a = partes.length > 0 && !partes[0].isEmpty() ? partes[0].substring(0, 1) : "";
        String b = partes.length > 1 ? partes[1].substring(0, 1) : "";
        return (a + b).toUpperCase();
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public String getClaveHash() {
        return claveHash;
    }
}
