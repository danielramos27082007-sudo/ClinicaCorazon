package com.clinica.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pago implements Entidad {
    private Integer id;
    private int idCita;
    private LocalDate fechaPago;
    private BigDecimal monto;
    private String metodoPago;
    private String estado;

    public Pago() {
    }

    public Pago(Integer id, int idCita, LocalDate fechaPago, BigDecimal monto, String metodoPago, String estado) {
        this.id = id;
        this.idCita = idCita;
        this.fechaPago = fechaPago;
        setMonto(monto);
        this.metodoPago = metodoPago;
        setEstado(estado);
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public int getIdCita() {
        return idCita;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public final void setMonto(BigDecimal monto) {
        if (monto == null || monto.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public final void setEstado(String estado) {
        if (estado == null || !estado.matches("Pendiente|Pagado|Anulado")) {
            throw new IllegalArgumentException("Estado de pago no valido: " + estado);
        }
        this.estado = estado;
    }
}
