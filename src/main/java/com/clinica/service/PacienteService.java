package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.model.Exportable;
import com.clinica.model.Paciente;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PacienteService {
    public record ResumenPacientes(int total, int mujeres, int hombres, int conCitaPendiente) {
    }

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final CitaDAO citaDAO = new CitaDAO();
    private final Repositorio<Paciente> repositorio = new Repositorio<>();
    private final Set<String> dnisRegistrados = new HashSet<>();

    public List<Paciente> listar() {
        List<Paciente> pacientes = pacienteDAO.listar();
        repositorio.reemplazarTodo(pacientes);
        dnisRegistrados.clear();
        for (Paciente p : pacientes) {
            dnisRegistrados.add(p.getDni());
        }
        return pacientes;
    }

    public List<Paciente> buscar(String texto) {
        List<Paciente> resultado = repositorio.todos();
        if (texto == null || texto.isBlank()) {
            return resultado;
        }
        Iterator<Paciente> it = resultado.iterator();
        while (it.hasNext()) {
            Paciente p = it.next();
            if (!p.coincideCon(texto)) {
                it.remove();
            }
        }
        return resultado;
    }

    public Paciente cargarDetalle(int idPaciente) {
        Paciente paciente = pacienteDAO.buscar(idPaciente)
                .orElseThrow(() -> new ValidacionException("El paciente ya no existe. Actualiza la lista."));

        citaDAO.listarPorPaciente(idPaciente).forEach(paciente::agregarCita);
        return paciente;
    }

    public ResumenPacientes resumen() {
        Map<String, Integer> porSexo = Filtros.contarPor(repositorio.todos(), p -> String.valueOf(p.getSexo()));
        return new ResumenPacientes(repositorio.tamano(), porSexo.getOrDefault("F", 0),
                porSexo.getOrDefault("M", 0), pacienteDAO.contarConCitaPendiente());
    }

    public Paciente guardar(Paciente paciente) {
        boolean dniCambio = paciente.esNueva() || repositorio.obtener(paciente.getId())
                .map(anterior -> !anterior.getDni().equals(paciente.getDni())).orElse(true);

        if (dniCambio && (dnisRegistrados.contains(paciente.getDni())
                || pacienteDAO.existeDni(paciente.getDni(), paciente.esNueva() ? 0 : paciente.getId()))) {
            throw new ValidacionException("Ya existe un paciente con el DNI " + paciente.getDni() + ".");
        }
        Paciente guardado = pacienteDAO.guardar(paciente);
        listar();
        return guardado;
    }

    public void eliminar(Paciente paciente) {
        int citas = pacienteDAO.contarCitas(paciente.getId());
        if (citas > 0) {
            throw new ValidacionException("No se puede eliminar a " + paciente.getNombreCompleto()
                    + " porque tiene " + citas + " cita(s) registrada(s).\n"
                    + "Las citas forman parte del historial de la clinica.");
        }
        pacienteDAO.eliminar(paciente.getId());
        repositorio.quitar(paciente.getId());
        dnisRegistrados.remove(paciente.getDni());
    }

    public List<Paciente> listarParaCombo() {
        return repositorio.estaVacio() ? listar() : repositorio.todos();
    }

    public String exportarCSV(List<Paciente> pacientes) {
        return Exportable.exportar(pacientes);
    }
}
