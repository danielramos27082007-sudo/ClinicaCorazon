package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.dao.ConsultaDAO;
import com.clinica.model.Cita;
import com.clinica.model.CitaVista;
import com.clinica.model.Consulta;
import com.clinica.model.ConsultaVista;
import com.clinica.model.EstadoCita;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultaService {
    public record ResumenConsultas(int registradas, int conReceta, int sinReceta, int porAtender) {
    }

    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final CitaDAO citaDAO = new CitaDAO();

    public List<ConsultaVista> listar() {
        return consultaDAO.listarVistas();
    }

    public List<ConsultaVista> buscar(List<ConsultaVista> consultas, String texto) {
        return Filtros.filtrar(consultas, c -> c.coincideCon(texto));
    }

    public List<CitaVista> citasPorAtender() {
        List<CitaVista> citas = new ArrayList<>();
        for (Cita c : citaDAO.buscar(LocalDate.of(1900, 1, 1), LocalDate.now(), EstadoCita.PENDIENTE)) {
            citas.add(CitaVista.desde(c));
        }
        return citas;
    }

    public ResumenConsultas resumen(List<ConsultaVista> consultas) {
        int conReceta = Filtros.filtrar(consultas, ConsultaVista::tieneReceta).size();
        return new ResumenConsultas(consultas.size(), conReceta, consultas.size() - conReceta,
                citasPorAtender().size());
    }

    public void actualizar(ConsultaVista c, String sintomas, String diagnostico, String tratamiento,
            String observaciones) {
        List<String> errores = new ArrayList<>();
        if (diagnostico == null || diagnostico.isBlank()) {
            errores.add("El diagnóstico es obligatorio.");
        }
        revisarLargo(sintomas, "Síntomas", errores);
        revisarLargo(diagnostico, "Diagnóstico", errores);
        revisarLargo(tratamiento, "Tratamiento", errores);
        revisarLargo(observaciones, "Observaciones", errores);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        consultaDAO.actualizar(new Consulta(c.idConsulta(), c.idCita(), c.fecha(), vacio(sintomas), diagnostico.trim(),
                vacio(tratamiento), vacio(observaciones)));
    }

    private static void revisarLargo(String texto, String campo, List<String> errores) {
        if (texto != null && texto.trim().length() > 500) {
            errores.add(campo + " no puede superar 500 caracteres.");
        }
    }

    private static String vacio(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
