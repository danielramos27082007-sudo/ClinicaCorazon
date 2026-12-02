package com.clinica.model;

import java.time.LocalDate;

public class HistoriaClinica implements Entidad {
    private Integer id;
    private LocalDate fechaApertura;
    private String grupoSanguineo;
    private String alergias;
    private String antecedentes;

    HistoriaClinica(Integer id, LocalDate fechaApertura, String grupoSanguineo,
            String alergias, String antecedentes) {
        this.id = id;
        this.fechaApertura = fechaApertura == null ? LocalDate.now() : fechaApertura;
        setGrupoSanguineo(grupoSanguineo);
        this.alergias = vacioANull(alergias);
        this.antecedentes = vacioANull(antecedentes);
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    public boolean tieneAlergias() {
        return alergias != null && !alergias.toLowerCase().startsWith("ninguna");
    }

    public String getCodigo() {
        return id == null ? "Nueva" : String.format("HC-%04d", id);
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }

    public final void setGrupoSanguineo(String grupoSanguineo) {
        if (grupoSanguineo != null && !grupoSanguineo.isBlank()
                && !grupoSanguineo.matches("(A|B|AB|O)[+-]")) {
            throw new IllegalArgumentException("Grupo sanguineo no valido: " + grupoSanguineo);
        }
        this.grupoSanguineo = vacioANull(grupoSanguineo);
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = vacioANull(alergias);
    }

    public String getAntecedentes() {
        return antecedentes;
    }

    public void setAntecedentes(String antecedentes) {
        this.antecedentes = vacioANull(antecedentes);
    }
}
