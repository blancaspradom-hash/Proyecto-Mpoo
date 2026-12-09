package com.clinica.model;

public class SolicitudEstudio extends EntidadAuditable {
    private final String citaId;
    private final String laboratorioClinicoId;
    private final String tipoEstudio;
    private String indicaciones;

    public SolicitudEstudio(String id,
                            String citaId,
                            String laboratorioClinicoId,
                            String tipoEstudio,
                            String indicaciones,
                            String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (citaId == null || citaId.isBlank()) {
            throw new IllegalArgumentException("El ID de la cita es obligatorio.");
        }
        if (laboratorioClinicoId == null || laboratorioClinicoId.isBlank()) {
            throw new IllegalArgumentException("El laboratorio clínico es obligatorio.");
        }
        if (tipoEstudio == null || tipoEstudio.isBlank()) {
            throw new IllegalArgumentException("El tipo de estudio es obligatorio.");
        }
        this.citaId = citaId.trim();
        this.laboratorioClinicoId = laboratorioClinicoId.trim();
        this.tipoEstudio = tipoEstudio.trim();
        this.indicaciones = indicaciones != null ? indicaciones.trim() : "";
    }

    public String getCitaId() {
        return citaId;
    }

    public String getLaboratorioClinicoId() {
        return laboratorioClinicoId;
    }

    public String getTipoEstudio() {
        return tipoEstudio;
    }

    public String getIndicaciones() {
        return indicaciones;
    }
}