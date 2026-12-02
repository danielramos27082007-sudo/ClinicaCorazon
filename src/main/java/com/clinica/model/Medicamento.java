package com.clinica.model;

import java.math.BigDecimal;

public class Medicamento implements Entidad {
    public static final int STOCK_MINIMO = 40;

    private Integer id;
    private String nombre;
    private String presentacion;
    private BigDecimal precio;
    private int stock;

    public Medicamento() {
    }

    public Medicamento(Integer id, String nombre, String presentacion, BigDecimal precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.presentacion = presentacion;
        setPrecio(precio);
        setStock(stock);
    }

    public boolean tieneStockBajo() {
        return stock < STOCK_MINIMO;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public final void setPrecio(BigDecimal precio) {
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser mayor o igual a 0.");
        }
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public final void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock debe ser mayor o igual a 0.");
        }
        this.stock = stock;
    }
}
