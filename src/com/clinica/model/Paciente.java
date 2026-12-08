package com.clinica.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Paciente extends Persona {
    private final String username;
    private String contactoEmergencia;
    private final List<String> alergias;

    public Paciente(String id,
                    String nombreCompleto,
                    String email,
                    String telefono,
                    String username,
                    String contactoEmergencia,
                    String usuarioCreacionId) {
        super(id, nombreCompleto, email, telefono, usuarioCreacionId);
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        this.username = username.trim().toLowerCase();
        this.contactoEmergencia = contactoEmergencia != null ? contactoEmergencia.trim() : "";
        this.alergias = new ArrayList<>();
    }

    public void registrarAlergia(String alergia, String usuarioModifId) {
        if (alergia == null || alergia.isBlank()) {
            throw new IllegalArgumentException("La alergia no puede estar vacía.");
        }
        String limpia = alergia.trim();
        if (!alergias.contains(limpia)) {
            alergias.add(limpia);
            registrarModificacion(usuarioModifId);
        }
    }

    public void actualizarContactoEmergencia(String contactoEmergencia, String usuarioModifId) {
        this.contactoEmergencia = contactoEmergencia != null ? contactoEmergencia.trim() : "";
        registrarModificacion(usuarioModifId);
    }

    @Override
    public String getRol() {
        return "PACIENTE";
    }

    public String getUsername() {
        return username;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public List<String> getAlergias() {
        return Collections.unmodifiableList(alergias);
    }
}
