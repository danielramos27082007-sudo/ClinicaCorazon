package com.clinica.model;

import java.util.List;
import java.util.Map;

public record DatosPanel(
        IndicadoresPanel indicadores,
        List<ResumenIngresos> ingresosPorMetodo,
        List<ConteoEspecialidad> citasPorEspecialidad,
        Map<String, Integer> citasPorEstado,
        List<CitaVista> proximasCitas,
        List<Medicamento> menorStock) {
}
