package com.clinica.service;

import com.clinica.dao.ConsultaDAO;
import com.clinica.dao.HistoriaClinicaDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.dao.SQL;
import com.clinica.model.Consulta;
import com.clinica.model.HistoriaClinica;
import com.clinica.model.Paciente;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HistoriaService {
    public record ResumenHistorias(int abiertas, int conAlergias, String grupoMasComun, int conAntecedentes,
            int sinHistoria) {
    }

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final HistoriaClinicaDAO historiaDAO = new HistoriaClinicaDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private List<Paciente> pacientes = new ArrayList<>();

    public List<Paciente> listar() {
        pacientes = pacienteDAO.listar();
        List<Paciente> conHistoria = Filtros.filtrar(pacientes, p -> p.getHistoria().isPresent());
        conHistoria.sort(Comparator.comparing(p -> p.getHistoria().get().getId()));
        return conHistoria;
    }

    public List<Paciente> buscar(List<Paciente> lista, String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return Filtros.filtrar(lista, p -> p.coincideCon(texto)
                || p.getHistoria().map(h -> h.getCodigo().toLowerCase().contains(t)).orElse(false));
    }

    public List<Paciente> pacientesSinHistoria() {
        return Filtros.filtrar(pacientes, p -> p.getHistoria().isEmpty());
    }

    public ResumenHistorias resumen() {
        List<HistoriaClinica> historias = new ArrayList<>();
        for (Paciente p : pacientes) {
            p.getHistoria().ifPresent(historias::add);
        }
        int alergias = Filtros.filtrar(historias, HistoriaClinica::tieneAlergias).size();
        int antecedentes = Filtros.filtrar(historias, h -> h.getAntecedentes() != null
                && !h.getAntecedentes().toLowerCase().startsWith("sin antecedentes")).size();
        Map<String, Integer> grupos = Filtros.contarPor(
                Filtros.filtrar(historias, h -> h.getGrupoSanguineo() != null), HistoriaClinica::getGrupoSanguineo);
        String comun = grupos.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("-");
        return new ResumenHistorias(historias.size(), alergias, comun, antecedentes, pacientes.size() - historias.size());
    }

    public Optional<Consulta> ultimaConsulta(int idPaciente) {
        return consultaDAO.ultimaDelPaciente(idPaciente);
    }

    public HistoriaClinica guardar(Paciente paciente, String grupo, String alergias, String antecedentes) {
        List<String> errores = new ArrayList<>();
        if (alergias != null && alergias.trim().length() > 250) {
            errores.add("Alergias no puede superar 250 caracteres.");
        }
        if (antecedentes != null && antecedentes.trim().length() > 500) {
            errores.add("Antecedentes no puede superar 500 caracteres.");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        Optional<HistoriaClinica> anterior = paciente.getHistoria();
        HistoriaClinica h = paciente.abrirHistoria(anterior.map(HistoriaClinica::getId).orElse(null),
                anterior.map(HistoriaClinica::getFechaApertura).orElse(LocalDate.now()), grupo, alergias, antecedentes);
        return SQL.enTransaccion(con -> {
            historiaDAO.guardar(con, paciente.getId(), h);
            return h;
        });
    }
}
