package com.clinica.model;

public class DetalleReceta implements Entidad {
    private Integer id;
    private int idReceta;
    private Medicamento medicamento;
    private String dosis;
    private String frecuencia;
    private String duracion;

    public DetalleReceta() {
    }

    public DetalleReceta(Medicamento medicamento, String dosis, String frecuencia, String duracion) {
        setMedicamento(medicamento);
        setDosis(dosis);
        this.frecuencia = limpiar(frecuencia);
        this.duracion = limpiar(duracion);
    }

    public DetalleReceta(Integer id, int idReceta, Medicamento medicamento, String dosis, String frecuencia,
            String duracion) {
        this.id = id;
        this.idReceta = idReceta;
        this.medicamento = medicamento;
        this.dosis = dosis;
        this.frecuencia = frecuencia;
        this.duracion = duracion;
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

    public int getIdReceta() {
        return idReceta;
    }

    public void setIdReceta(int idReceta) {
        this.idReceta = idReceta;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public final void setMedicamento(Medicamento medicamento) {
        if (medicamento == null) {
            throw new IllegalArgumentException("Selecciona el medicamento.");
        }
        this.medicamento = medicamento;
    }

    public String getDosis() {
        return dosis;
    }

    public final void setDosis(String dosis) {
        if (dosis == null || dosis.isBlank()) {
            throw new IllegalArgumentException("La dosis es obligatoria.");
        }
        this.dosis = dosis.trim();
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public String getDuracion() {
        return duracion;
    }
}
