package com.clinica.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Hospital {
    private final String nombre;
    private final List<Clinica> clinicas = new ArrayList<>();
    private final List<Farmacia> farmacias = new ArrayList<>();
    private final List<LaboratorioClinico> laboratorios = new ArrayList<>();
    private final List<String> especialidadesCatalogo = new ArrayList<>();
    private final List<String> padecimientosCatalogo = new ArrayList<>();
    private final Map<String, Expediente> expedientesPorPaciente = new HashMap<>();

    public Hospital(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del hospital es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public void agregarClinica(Clinica clinica) {
        if (clinica == null) {
            throw new IllegalArgumentException("La clínica no puede ser nula.");
        }
        clinicas.add(clinica);
    }

    public void agregarFarmacia(Farmacia farmacia) {
        if (farmacia == null) {
            throw new IllegalArgumentException("La farmacia no puede ser nula.");
        }
        farmacias.add(farmacia);
    }

    public void agregarLaboratorio(LaboratorioClinico laboratorio) {
        if (laboratorio == null) {
            throw new IllegalArgumentException("El laboratorio no puede ser nulo.");
        }
        laboratorios.add(laboratorio);
    }

    public void registrarEspecialidad(String especialidad) {
        if (especialidad != null && !especialidad.isBlank()) {
            String limpia = especialidad.trim();
            if (!especialidadesCatalogo.contains(limpia)) {
                especialidadesCatalogo.add(limpia);
            }
        }
    }

    public void registrarPadecimientoEnCatalogo(String padecimiento) {
        if (padecimiento != null && !padecimiento.isBlank()) {
            String limpia = padecimiento.trim();
            if (!padecimientosCatalogo.contains(limpia)) {
                padecimientosCatalogo.add(limpia);
            }
        }
    }

    public Expediente crearExpedienteSiNoExiste(String expedienteId,
                                               String pacienteId,
                                               String curp,
                                               String nss,
                                               String tipoSangre,
                                               String usuarioCreacionId) {
        return expedientesPorPaciente.computeIfAbsent(
                pacienteId,
                k -> new Expediente(expedienteId, pacienteId, curp, nss, tipoSangre, usuarioCreacionId)
        );
    }

    public Expediente consultarExpediente(String pacienteId) {
        Expediente exp = expedientesPorPaciente.get(pacienteId);
        if (exp == null) {
            throw new IllegalArgumentException("No existe expediente para el paciente con ID: " + pacienteId);
        }
        return exp;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Clinica> getClinicas() {
        return Collections.unmodifiableList(clinicas);
    }

    public List<Farmacia> getFarmacias() {
        return Collections.unmodifiableList(farmacias);
    }

    public List<LaboratorioClinico> getLaboratorios() {
        return Collections.unmodifiableList(laboratorios);
    }

    public List<String> getEspecialidadesCatalogo() {
        return Collections.unmodifiableList(especialidadesCatalogo);
    }

    public List<String> getPadecimientosCatalogo() {
        return Collections.unmodifiableList(padecimientosCatalogo);
    }
}
