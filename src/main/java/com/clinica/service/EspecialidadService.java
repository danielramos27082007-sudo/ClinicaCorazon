package com.clinica.service;

import com.clinica.dao.EspecialidadDAO;
import com.clinica.dao.MedicoDAO;
import com.clinica.model.Especialidad;
import com.clinica.model.EspecialidadResumen;
import com.clinica.model.Medico;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EspecialidadService {
    public record ResumenEspecialidades(int total, int medicos, Optional<EspecialidadResumen> masSolicitada,
            int sinMedico) {
    }

    private final EspecialidadDAO especialidadDAO = new EspecialidadDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();

    public List<Medico> medicos(Especialidad especialidad) {
        return medicoDAO.listarPorEspecialidad(especialidad.getId());
    }

    public List<EspecialidadResumen> listar() {
        return especialidadDAO.listarResumen();
    }

    public List<EspecialidadResumen> buscar(List<EspecialidadResumen> lista, String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return Filtros.filtrar(lista, e -> t.isEmpty() || e.especialidad().getNombre().toLowerCase().contains(t)
                || (e.especialidad().getDescripcion() != null
                && e.especialidad().getDescripcion().toLowerCase().contains(t)));
    }

    public ResumenEspecialidades resumen(List<EspecialidadResumen> lista) {
        int medicos = 0;
        int sinMedico = 0;
        for (EspecialidadResumen e : lista) {
            medicos += e.medicos();
            if (e.medicos() == 0) {
                sinMedico++;
            }
        }
        Optional<EspecialidadResumen> top = lista.stream().filter(e -> e.citas() > 0)
                .max(Comparator.comparingInt(EspecialidadResumen::citas));
        return new ResumenEspecialidades(lista.size(), medicos, top, sinMedico);
    }

    public Especialidad guardar(Integer id, String nombre, String descripcion) {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) {
            errores.add("El nombre es obligatorio.");
        } else if (nombre.trim().length() > 100) {
            errores.add("El nombre no puede superar 100 caracteres.");
        }
        if (descripcion != null && descripcion.trim().length() > 200) {
            errores.add("La descripción no puede superar 200 caracteres.");
        }
        if (errores.isEmpty() && especialidadDAO.existeNombre(nombre.trim(), id == null ? 0 : id)) {
            errores.add("Ya existe la especialidad " + nombre.trim() + ".");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        Especialidad e = new Especialidad(id, nombre.trim(),
                descripcion == null || descripcion.isBlank() ? null : descripcion.trim());
        return especialidadDAO.guardar(e);
    }

    public void eliminar(EspecialidadResumen e) {
        if (e.medicos() > 0) {
            throw new ValidacionException("No se puede eliminar " + e.especialidad().getNombre() + " porque tiene "
                    + e.medicos() + " médico(s) asignado(s).");
        }
        especialidadDAO.eliminar(e.especialidad().getId());
    }
}
