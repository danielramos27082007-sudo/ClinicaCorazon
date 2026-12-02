package com.clinica.model;

public record IndicadoresPanel(
        double ingresosCobrados,
        int pagosCobrados,
        int citasPendientes,
        int citasVencidas,
        int pacientes,
        int historias,
        int medicamentos,
        int medicamentosStockBajo) {
    public int citasPorVenir() {
        return citasPendientes - citasVencidas;
    }
}
