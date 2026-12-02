package com.clinica.service;

import com.clinica.dao.EspecialidadDAO;
import com.clinica.dao.MedicoDAO;
import com.clinica.model.Especialidad;
import com.clinica.model.Exportable;
import com.clinica.model.Medico;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MedicoService {
    public record ResumenMedicos(int medicos, int especialidadesCubiertas, int especialidadesTotales,
            Optional<Medico> conMasCitas, int citasTotales) {
    }

    private final MedicoDAO medicoDAO = new MedicoDAO();
    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final Map<Integer, Medico> medicos = new LinkedHashMap<>();
    private List<Especialidad> especialidades = new ArrayList<>();

    public List<Medico> listar() {
        medicos.clear();
        for (Medico m : medicoDAO.listar()) {
            medicos.put(m.getId(), m);
        }
        especialidades = especialidadDAO.listar();
        return new ArrayList<>(medicos.values());
    }

    public List<Especialidad> especialidades() {
        if (especialidades.isEmpty()) {
            especialidades = especialidadDAO.listar();
        }
        return especialidades;
    }

    public Optional<Medico> obtener(int id) {
        return Optional.ofNullable(medicos.get(id));
    }

    public List<Medico> filtrar(Especialidad especialidad, String texto) {
        return Filtros.filtrar(medicos.values(),
                m -> (especialidad == null || especialidad.equals(m.getEspecialidad())) && m.coincideCon(texto));
    }

    public List<Medico> porEspecialidad(Especialidad especialidad) {
        return medicoDAO.listarPorEspecialidad(especialidad.getId());
    }

    public ResumenMedicos resumen() {
        Set<Integer> cubiertas = new HashSet<>();
        int citas = 0;
        for (Medico m : medicos.values()) {
            cubiertas.add(m.getEspecialidad().getId());
            citas += m.getCantidadCitas();
        }
        Optional<Medico> top = medicos.values().stream().max(Comparator.comparingInt(Medico::getCantidadCitas));
        return new ResumenMedicos(medicos.size(), cubiertas.size(), especialidades.size(), top, citas);
    }

    public Medico guardar(Medico medico) {
        int idActual = medico.esNueva() ? 0 : medico.getId();
        if (medicoDAO.existeCmp(medico.getCmp(), idActual)) {
            throw new ValidacionException("Ya existe un medico con el CMP " + medico.getCmp() + ".");
        }
        Medico guardado = medicoDAO.guardar(medico);
        listar();
        return guardado;
    }

    public void eliminar(Medico medico) {
        int citas = medicoDAO.contarCitas(medico.getId());
        if (citas > 0) {
            throw new ValidacionException("No se puede eliminar a Dr(a). " + medico.getNombreCompleto()
                    + " porque tiene " + citas + " cita(s) registrada(s).");
        }
        medicoDAO.eliminar(medico.getId());
        medicos.remove(medico.getId());
    }

    public String exportarCSV(List<Medico> lista) {
        return Exportable.exportar(lista);
    }
}
