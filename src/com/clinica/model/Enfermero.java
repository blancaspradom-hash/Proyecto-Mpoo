package com.clinica.model;

public class Enfermero extends Persona {
    private final String cedula;
    private String turno;
    private String areaAsignada;

    public Enfermero(String id,
                     String nombreCompleto,
                     String email,
                     String telefono,
                     String cedula,
                     String turno,
                     String areaAsignada,
                     String usuarioCreacionId) {
        super(id, nombreCompleto, email, telefono, usuarioCreacionId);
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cédula de enfermería es obligatoria.");
        }
        this.cedula = cedula.trim();
        this.turno = turno != null && !turno.isBlank() ? turno.trim() : "MATUTINO";
        this.areaAsignada = areaAsignada != null ? areaAsignada.trim() : "GENERAL";
    }

    public void asignarTurnoYArea(String nuevoTurno, String nuevaArea, String usuarioModifId) {
        if (nuevoTurno != null && !nuevoTurno.isBlank()) {
            this.turno = nuevoTurno.trim();
        }
        if (nuevaArea != null && !nuevaArea.isBlank()) {
            this.areaAsignada = nuevaArea.trim();
        }
        registrarModificacion(usuarioModifId);
    }

    @Override
    public String getRol() {
        return "ENFERMERO";
    }

    public String getCedula() {
        return cedula;
    }

    public String getTurno() {
        return turno;
    }

    public String getAreaAsignada() {
        return areaAsignada;
    }
}
