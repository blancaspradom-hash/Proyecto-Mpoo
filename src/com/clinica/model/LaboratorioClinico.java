package com.clinica.model;

public class LaboratorioClinico extends EntidadAuditable {
    private String nombre;
    private String direccion;
    private String numTelefono;

    public LaboratorioClinico(String id,
                              String nombre,
                              String direccion,
                              String numTelefono,
                              String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del laboratorio es obligatorio.");
        }
        this.nombre = nombre.trim();
        this.direccion = direccion != null ? direccion.trim() : "";
        this.numTelefono = numTelefono != null ? numTelefono.trim() : "";
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getNumTelefono() {
        return numTelefono;
    }
}
