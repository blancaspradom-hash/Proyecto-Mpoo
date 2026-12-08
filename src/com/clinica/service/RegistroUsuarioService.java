package com.clinica.service;

import com.clinica.model.Enfermero;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.model.Persona;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RegistroUsuarioService {
    private final List<Persona> personas = new ArrayList<>();
    private final Set<String> correosRegistrados = new HashSet<>();
    private final Set<String> cedulasRegistradas = new HashSet<>();

    public Paciente registrarPaciente(String id,
                                      String nombreCompleto,
                                      String email,
                                      String telefono,
                                      String contactoEmergencia,
                                      String usuarioCreacionId) {
        validarCorreoUnico(email);
        String username = generarUsername(nombreCompleto);
        Paciente paciente = new Paciente(
                id, nombreCompleto, email, telefono, username, contactoEmergencia, usuarioCreacionId
        );
        personas.add(paciente);
        correosRegistrados.add(paciente.getEmail());
        return paciente;
    }

    public Medico registrarMedico(String id,
                                  String nombreCompleto,
                                  String email,
                                  String telefono,
                                  String cedulaProfesional,
                                  String especialidad,
                                  String usuarioCreacionId) {
        validarCorreoUnico(email);
        validarCedulaUnica(cedulaProfesional);
        String username = generarUsername(nombreCompleto);
        Medico medico = new Medico(
                id, nombreCompleto, email, telefono, username, cedulaProfesional, especialidad, usuarioCreacionId
        );
        personas.add(medico);
        correosRegistrados.add(medico.getEmail());
        cedulasRegistradas.add(medico.getCedulaProfesional());
        return medico;
    }

    public Enfermero registrarEnfermero(String id,
                                        String nombreCompleto,
                                        String email,
                                        String telefono,
                                        String cedula,
                                        String turno,
                                        String areaAsignada,
                                        String usuarioCreacionId) {
        validarCorreoUnico(email);
        validarCedulaUnica(cedula);
        Enfermero enfermero = new Enfermero(
                id, nombreCompleto, email, telefono, cedula, turno, areaAsignada, usuarioCreacionId
        );
        personas.add(enfermero);
        correosRegistrados.add(enfermero.getEmail());
        cedulasRegistradas.add(enfermero.getCedula());
        return enfermero;
    }

    private void validarCorreoUnico(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        String normalizado = email.trim().toLowerCase();
        if (correosRegistrados.contains(normalizado)) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el correo: " + normalizado);
        }
    }

    private void validarCedulaUnica(String cedula) {
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cédula es obligatoria.");
        }
        String limpia = cedula.trim();
        if (cedulasRegistradas.contains(limpia)) {
            throw new IllegalArgumentException("Ya existe un profesional registrado con la cédula: " + limpia);
        }
    }

    public String generarUsername(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("No se puede generar username sin nombre.");
        }
        String sinAcentos = Normalizer.normalize(nombreCompleto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
        String[] partes = sinAcentos.split("\\s+");
        String nombre1 = partes[0].replaceAll("[^a-z0-9]", "");
        String apellido1 = partes.length > 1 ? partes[1].replaceAll("[^a-z0-9]", "") : "usuario";
        String base = nombre1 + "_" + apellido1;

        String candidato = base;
        int contador = 1;
        while (existeUsername(candidato)) {
            candidato = base + contador;
            contador++;
        }
        return candidato;
    }

    private boolean existeUsername(String username) {
        for (Persona p : personas) {
            if (p instanceof Paciente pac && pac.getUsername().equals(username)) {
                return true;
            }
            if (p instanceof Medico med && med.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    public List<Persona> listarPersonas() {
        return List.copyOf(personas);
    }
}
