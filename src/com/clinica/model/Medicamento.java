package com.clinica.model;

public class Medicamento extends EntidadAuditable {
    private final String codigo;
    private String nombre;
    private String presentacion;
    private int stock;
    private double precioUnitario;

    public Medicamento(String id,
                       String codigo,
                       String nombre,
                       String presentacion,
                       int stockInicial,
                       double precioUnitario,
                       String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del medicamento es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del medicamento es obligatorio.");
        }
        if (stockInicial < 0) {
            throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
        }
        if (precioUnitario < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.presentacion = presentacion != null ? presentacion.trim() : "Estándar";
        this.stock = stockInicial;
        this.precioUnitario = precioUnitario;
    }

    public void surtirStock(int cantidad, String usuarioModifId) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a surtir debe ser mayor a cero.");
        }
        this.stock += cantidad;
        registrarModificacion(usuarioModifId);
    }

    public void dispensarStock(int cantidad, String usuarioModifId) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a dispensar debe ser mayor a cero.");
        }
        if (!isEstadoActivo()) {
            throw new IllegalStateException("El medicamento está inactivo.");
        }
        if (this.stock < cantidad) {
            throw new IllegalStateException("Stock insuficiente para el medicamento: " + nombre);
        }
        this.stock -= cantidad;
        registrarModificacion(usuarioModifId);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public int getStock() {
        return stock;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }
}
