package com.clinica.model;

public class Medico extends Persona {
    private final String username;
    private final String cedulaProfesional;
    private String especialidad;

    public Medico(String id,
                  String nombreCompleto,
                  String email,
                  String telefono,
                  String username,
                  String cedulaProfesional,
                  String especialidad,
                  String usuarioCreacionId) {
        super(id, nombreCompleto, email, telefono, usuarioCreacionId);
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (cedulaProfesional == null || cedulaProfesional.isBlank()) {
            throw new IllegalArgumentException("La cédula profesional es obligatoria.");
        }
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad es obligatoria.");
        }
        this.username = username.trim().toLowerCase();
        this.cedulaProfesional = cedulaProfesional.trim();
        this.especialidad = especialidad.trim();
    }

    public void cambiarEspecialidad(String nuevaEspecialidad, String usuarioModifId) {
        if (nuevaEspecialidad == null || nuevaEspecialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad no puede estar vacía.");
        }
        this.especialidad = nuevaEspecialidad.trim();
        registrarModificacion(usuarioModifId);
    }

    @Override
    public String getRol() {
        return "MEDICO";
    }

    public String getUsername() {
        return username;
    }

    public String getCedulaProfesional() {
        return cedulaProfesional;
    }

    public String getEspecialidad() {
        return especialidad;
    }
}
