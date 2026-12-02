package com.clinica.service;

import com.clinica.dao.ConsultaDAO;
import com.clinica.dao.MedicamentoDAO;
import com.clinica.dao.RecetaDAO;
import com.clinica.model.ConsultaVista;
import com.clinica.model.DetalleReceta;
import com.clinica.model.Medicamento;
import com.clinica.model.Receta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecetaService {
    public record ResumenRecetas(int recetas, int lineas, double promedio, int hoy) {
    }

    private final RecetaDAO recetaDAO = new RecetaDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();

    public List<Receta> listar() {
        return recetaDAO.listar();
    }

    public List<Receta> buscar(List<Receta> recetas, String texto) {
        return Filtros.buscar(recetas, texto);
    }

    public ResumenRecetas resumen(List<Receta> recetas) {
        int lineas = 0;
        int hoy = 0;
        for (Receta r : recetas) {
            lineas += r.getCantidadMedicamentos();
            if (LocalDate.now().equals(r.getFechaEmision())) {
                hoy++;
            }
        }
        return new ResumenRecetas(recetas.size(), lineas, recetas.isEmpty() ? 0 : (double) lineas / recetas.size(), hoy);
    }

    public Receta detalle(int idReceta) {
        return recetaDAO.buscarConDetalles(idReceta)
                .orElseThrow(() -> new ValidacionException("La receta ya no existe. Actualiza la lista."));
    }

    public List<ConsultaVista> consultasSinReceta() {
        return Filtros.filtrar(consultaDAO.listarVistas(), c -> !c.tieneReceta());
    }

    public List<Medicamento> medicamentos() {
        return medicamentoDAO.listar();
    }

    public Receta crear(ConsultaVista consulta, String indicaciones) {
        if (consulta == null) {
            throw new ValidacionException("Selecciona la consulta.");
        }
        if (recetaDAO.existeParaConsulta(consulta.idConsulta())) {
            throw new ValidacionException("Esa consulta ya tiene una receta. Agrega los medicamentos en ella.");
        }
        return recetaDAO.insertar(new Receta(consulta.idConsulta(), indicaciones));
    }

    public void actualizarIndicaciones(Receta receta, String indicaciones) {
        receta.setIndicaciones(indicaciones);
        recetaDAO.actualizar(receta);
    }

    public DetalleReceta agregarMedicamento(Receta receta, Medicamento medicamento, String dosis, String frecuencia,
            String duracion) {
        List<String> errores = new ArrayList<>();
        if (medicamento == null) {
            errores.add("Selecciona el medicamento.");
        } else if (receta.contieneMedicamento(medicamento.getId())) {
            errores.add("Ese medicamento ya está en la receta.");
        }
        if (dosis == null || dosis.isBlank()) {
            errores.add("La dosis es obligatoria.");
        }
        for (String[] campo : new String[][]{{dosis, "Dosis"}, {frecuencia, "Frecuencia"}, {duracion, "Duración"}}) {
            if (campo[0] != null && campo[0].trim().length() > 100) {
                errores.add(campo[1] + " no puede superar 100 caracteres.");
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        DetalleReceta d = new DetalleReceta(medicamento, dosis, frecuencia, duracion);
        d.setIdReceta(receta.getId());
        return recetaDAO.agregarDetalle(d);
    }

    public void quitarMedicamento(DetalleReceta detalle) {
        recetaDAO.quitarDetalle(detalle.getId());
    }

    public void eliminar(Receta receta) {
        recetaDAO.eliminar(receta.getId());
    }
}
