package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.dao.PagoDAO;
import com.clinica.model.Cita;
import com.clinica.model.CitaVista;
import com.clinica.model.EstadoCita;
import com.clinica.model.Pago;
import com.clinica.model.PagoVista;
import com.clinica.model.ResumenIngresos;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PagoService {
    public static final String[] METODOS = {"Efectivo", "Yape", "Plin", "Tarjeta", "Transferencia"};

    public record ResumenPagos(double cobrado, double pendiente, int cantidadPendientes, int registrados,
            double ticketPromedio, List<ResumenIngresos> porMetodo, Map<String, Integer> porEstado) {
    }

    private final PagoDAO pagoDAO = new PagoDAO();
    private final CitaDAO citaDAO = new CitaDAO();

    public List<PagoVista> listar() {
        return pagoDAO.listarVistas();
    }

    public List<PagoVista> buscar(List<PagoVista> pagos, String texto, String estado) {
        return Filtros.filtrar(pagos, p -> p.coincideCon(texto) && (estado == null || estado.equals(p.estado())));
    }

    public ResumenPagos resumen(List<PagoVista> pagos) {
        double cobrado = 0;
        double pendiente = 0;
        int pagados = 0;
        int pendientes = 0;
        Map<String, Double> metodos = new LinkedHashMap<>();
        Map<String, Integer> estados = new LinkedHashMap<>();
        estados.put("Pagado", 0);
        estados.put("Pendiente", 0);
        estados.put("Anulado", 0);
        for (PagoVista p : pagos) {
            estados.merge(p.estado(), 1, Integer::sum);
            double monto = p.monto().doubleValue();
            if ("Pagado".equals(p.estado())) {
                cobrado += monto;
                pagados++;
                metodos.merge(p.metodo() == null ? "Sin método" : p.metodo(), monto, Double::sum);
            } else if ("Pendiente".equals(p.estado())) {
                pendiente += monto;
                pendientes++;
            }
        }
        List<ResumenIngresos> porMetodo = new ArrayList<>();
        metodos.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> porMetodo.add(new ResumenIngresos(e.getKey(), e.getValue())));
        return new ResumenPagos(cobrado, pendiente, pendientes, pagos.size(), pagados == 0 ? 0 : cobrado / pagados,
                porMetodo, estados);
    }

    public List<CitaVista> citasSinPago() {
        Set<Integer> conPago = new HashSet<>();
        for (Pago p : pagoDAO.listar()) {
            if (!"Anulado".equals(p.getEstado())) {
                conPago.add(p.getIdCita());
            }
        }
        List<CitaVista> citas = new ArrayList<>();
        for (Cita c : citaDAO.listar()) {
            if (c.getEstado() != EstadoCita.CANCELADA && !conPago.contains(c.getId())) {
                citas.add(CitaVista.desde(c));
            }
        }
        return citas.reversed();
    }

    public Pago registrar(CitaVista cita, String montoTexto, String metodo, String estado) {
        List<String> errores = new ArrayList<>();
        if (cita == null) {
            errores.add("Selecciona la cita.");
        }
        BigDecimal monto = leerMonto(montoTexto, errores);
        if (!"Pendiente".equals(estado) && !"Pagado".equals(estado)) {
            errores.add("El estado debe ser Pendiente o Pagado.");
        }
        if ("Pagado".equals(estado) && (metodo == null || metodo.isBlank())) {
            errores.add("Indica el método de pago.");
        }
        if (cita != null && errores.isEmpty() && pagoDAO.existeActivo(cita.idCita())) {
            errores.add("La cita #" + cita.idCita() + " ya tiene un pago registrado.");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        Pago pago = new Pago(null, cita.idCita(), LocalDate.now(), monto, metodo, estado);
        return pagoDAO.insertar(pago);
    }

    public void cobrar(PagoVista pago, String metodo) {
        if (!"Pendiente".equals(pago.estado())) {
            throw new ValidacionException("Solo se pueden cobrar pagos Pendientes. Este pago está " + pago.estado() + ".");
        }
        if (metodo == null || metodo.isBlank()) {
            throw new ValidacionException("Indica el método de pago.");
        }
        pagoDAO.cambiarEstado(pago.idPago(), "Pagado", metodo, LocalDate.now());
    }

    public void anular(PagoVista pago) {
        if ("Anulado".equals(pago.estado())) {
            throw new ValidacionException("El pago ya está anulado.");
        }
        pagoDAO.cambiarEstado(pago.idPago(), "Anulado", pago.metodo(), pago.fechaPago());
    }

    private static BigDecimal leerMonto(String texto, List<String> errores) {
        try {
            BigDecimal monto = new BigDecimal(texto.trim().replace("S/", "").replace(",", ".").trim());
            if (monto.signum() <= 0) {
                errores.add("El monto debe ser mayor que 0.");
            } else if (monto.scale() > 2) {
                errores.add("El monto admite como máximo 2 decimales.");
            } else if (monto.compareTo(new BigDecimal("99999.99")) > 0) {
                errores.add("El monto es demasiado alto.");
            }
            return monto;
        } catch (NumberFormatException | NullPointerException e) {
            errores.add("El monto debe ser un número (ejemplo: 120.00).");
            return BigDecimal.ZERO;
        }
    }
}
