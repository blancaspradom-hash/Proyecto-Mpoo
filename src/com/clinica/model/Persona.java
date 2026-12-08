package com.clinica.model;

public abstract class Persona extends EntidadAuditable {
    private String nombreCompleto;
    private String email;
    private String telefono;

    protected Persona(String id, String nombreCompleto, String email, String telefono, String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        actualizarDatosContacto(nombreCompleto, email, telefono, usuarioCreacionId);
    }

    public final void actualizarDatosContacto(String nombreCompleto, String email, String telefono, String usuarioModifId) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        this.nombreCompleto = nombreCompleto.trim();
        this.email = email.trim().toLowerCase();
        this.telefono = telefono != null ? telefono.trim() : "";
        registrarModificacion(usuarioModifId);
    }

    public abstract String getRol();

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }
}
