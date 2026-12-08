package com.clinica.model;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class EntidadAuditable {
    private final String id;
    private boolean estadoActivo;
    private final LocalDateTime fechaCreacion;
    private LocalDateTime fechaModif;
    private String usuarioCreacionId;
    private String usuarioModifId;

    protected EntidadAuditable(String id, String usuarioCreacionId) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
        }
        this.id = id.trim();
        this.estadoActivo = true;
        this.fechaCreacion = LocalDateTime.now();
        this.fechaModif = this.fechaCreacion;
        this.usuarioCreacionId = usuarioCreacionId;
        this.usuarioModifId = usuarioCreacionId;
    }

    public void desactivar(String usuarioModifId) {
        if (!this.estadoActivo) {
            throw new IllegalStateException("El registro ya se encuentra inactivo.");
        }
        this.estadoActivo = false;
        registrarModificacion(usuarioModifId);
    }

    public void reactivar(String usuarioModifId) {
        if (this.estadoActivo) {
            throw new IllegalStateException("El registro ya se encuentra activo.");
        }
        this.estadoActivo = true;
        registrarModificacion(usuarioModifId);
    }

    protected void registrarModificacion(String usuarioModifId) {
        this.fechaModif = LocalDateTime.now();
        if (usuarioModifId != null && !usuarioModifId.isBlank()) {
            this.usuarioModifId = usuarioModifId.trim();
        }
    }

    public String getId() {
        return id;
    }

    public boolean isEstadoActivo() {
        return estadoActivo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaModif() {
        return fechaModif;
    }

    public String getUsuarioCreacionId() {
        return usuarioCreacionId;
    }

    public String getUsuarioModifId() {
        return usuarioModifId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntidadAuditable)) return false;
        EntidadAuditable that = (EntidadAuditable) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}