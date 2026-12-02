package com.clinica.service;

import com.clinica.dao.MedicamentoDAO;
import com.clinica.model.Medicamento;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MedicamentoService {
    public record ResumenMedicamentos(int total, int stockTotal, int stockBajo, double precioPromedio) {
    }

    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();
    private final Repositorio<Medicamento> repositorio = new Repositorio<>();

    public List<Medicamento> listar() {
        List<Medicamento> lista = medicamentoDAO.listar();
        repositorio.reemplazarTodo(lista);
        return lista;
    }

    public List<Medicamento> buscar(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return repositorio.filtrar(m -> t.isEmpty() || m.getNombre().toLowerCase().contains(t)
                || (m.getPresentacion() != null && m.getPresentacion().toLowerCase().contains(t)));
    }

    public ResumenMedicamentos resumen() {
        int stock = 0;
        int bajo = 0;
        double precios = 0;
        for (Medicamento m : repositorio.todos()) {
            stock += m.getStock();
            precios += m.getPrecio().doubleValue();
            if (m.tieneStockBajo()) {
                bajo++;
            }
        }
        int total = repositorio.tamano();
        return new ResumenMedicamentos(total, stock, bajo, total == 0 ? 0 : precios / total);
    }

    public Medicamento guardar(Integer id, String nombre, String presentacion, String precioTexto, String stockTexto) {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) {
            errores.add("El nombre es obligatorio.");
        } else if (nombre.trim().length() > 100) {
            errores.add("El nombre no puede superar 100 caracteres.");
        }
        if (presentacion != null && presentacion.trim().length() > 100) {
            errores.add("La presentación no puede superar 100 caracteres.");
        }
        BigDecimal precio = null;
        try {
            precio = new BigDecimal(precioTexto.trim().replace(",", "."));
            if (precio.signum() < 0) {
                errores.add("El precio debe ser mayor o igual a 0.");
            } else if (precio.scale() > 2) {
                errores.add("El precio admite como máximo 2 decimales.");
            } else if (precio.compareTo(new BigDecimal("99999999.99")) > 0) {
                errores.add("El precio es demasiado alto.");
            }
        } catch (NumberFormatException | NullPointerException e) {
            errores.add("El precio debe ser un número (ejemplo: 12.50).");
        }
        int stock = 0;
        try {
            stock = Integer.parseInt(stockTexto.trim());
            if (stock < 0) {
                errores.add("El stock debe ser mayor o igual a 0.");
            }
        } catch (NumberFormatException | NullPointerException e) {
            errores.add("El stock debe ser un número entero.");
        }
        String pres = presentacion == null || presentacion.isBlank() ? null : presentacion.trim();
        if (errores.isEmpty() && medicamentoDAO.existe(nombre.trim(), pres, id == null ? 0 : id)) {
            errores.add("Ya existe " + nombre.trim() + (pres == null ? "" : " " + pres) + ".");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        Medicamento m = new Medicamento(id, nombre.trim(), pres, precio, stock);
        return medicamentoDAO.guardar(m);
    }

    public void eliminar(Medicamento m) {
        int usos = medicamentoDAO.contarEnRecetas(m.getId());
        if (usos > 0) {
            throw new ValidacionException("No se puede eliminar " + m.getNombre() + " porque aparece en " + usos
                    + " receta(s).");
        }
        medicamentoDAO.eliminar(m.getId());
        repositorio.quitar(m.getId());
    }
}
