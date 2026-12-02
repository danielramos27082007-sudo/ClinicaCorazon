package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.dao.MedicoDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.dao.PanelDAO;
import com.clinica.model.Buscable;
import com.clinica.model.Cita;
import com.clinica.model.CitaVista;
import com.clinica.model.DatosPanel;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.model.Persona;
import java.util.ArrayList;
import java.util.List;

public class PanelService {
    private final PanelDAO panelDAO = new PanelDAO();
    private final CitaDAO citaDAO = new CitaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final MedicoDAO medicoDAO = new MedicoDAO();

    public DatosPanel cargar() {
        List<CitaVista> proximas = new ArrayList<>();
        for (Cita c : citaDAO.proximasPendientes(6)) {
            proximas.add(CitaVista.desde(c));
        }
        return new DatosPanel(
                panelDAO.indicadores(),
                panelDAO.ingresosPorMetodo(),
                panelDAO.citasPorEspecialidad(6),
                panelDAO.citasPorEstado(),
                proximas,
                panelDAO.menorStock(5));
    }

    public List<Persona> buscarPersonas(String texto) {
        List<Persona> personas = new ArrayList<>();
        for (Paciente p : pacienteDAO.listar()) {
            Persona persona = p;
            personas.add(persona);
        }
        for (Medico m : medicoDAO.listar()) {
            personas.add(m);
        }
        List<Persona> encontrados = new ArrayList<>();
        for (Persona persona : personas) {
            if (persona instanceof Buscable buscable && buscable.coincideCon(texto)) {
                encontrados.add(persona);
            }
            if (encontrados.size() == 10) {
                break;
            }
        }
        return encontrados;
    }
}
