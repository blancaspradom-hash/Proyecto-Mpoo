package com.clinica.service;

import com.clinica.model.AgendaMedico;
import com.clinica.model.Cita;
import com.clinica.model.EstadoCita;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

public class CitaService {
    private final List<Cita> citas = new ArrayList<>();
    private int secuenciaId = 1;

    public Cita agendarCita(AgendaMedico agenda,
                            String pacienteId,
                            LocalDateTime fechaHora,
                            String motivo,
                            String usuarioCreacionId) {
        if (agenda == null || !agenda.isEstadoActivo()) {
            throw new IllegalArgumentException("La agenda del médico no está activa.");
        }
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El ID del paciente es obligatorio.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora de la cita son obligatorias.");
        }
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La cita no se puede agendar en el pasado.");
        }
        if (!agenda.cubreBloqueDeUnaHora(fechaHora.getDayOfWeek(), fechaHora.toLocalTime())) {
            throw new IllegalArgumentException("La hora solicitada está fuera del horario disponible del médico.");
        }

        for (Cita existente : citas) {
            if (existente.getEstado() != EstadoCita.CANCELADA
                    && existente.getMedicoId().equals(agenda.getMedicoId())
                    && existente.seEmpalmaCon(fechaHora)) {
                throw new IllegalStateException("Ya existe una cita activa en ese horario.");
            }
        }

        String id = String.format("CIT-%04d", secuenciaId++);
        Cita cita = new Cita(id, pacienteId, agenda, fechaHora, motivo, usuarioCreacionId);
        citas.add(cita);
        return cita;
    }

    public Cita buscarPorId(String citaId) {
        if (citaId == null || citaId.isBlank()) {
            throw new IllegalArgumentException("El ID de la cita es obligatorio.");
        }
        for (Cita cita : citas) {
            if (cita.getId().equalsIgnoreCase(citaId.trim())) {
                return cita;
            }
        }
        throw new NoSuchElementException("No se encontró la cita con ID: " + citaId);
    }

    public void cancelarCita(String citaId, String usuarioModifId) {
        Cita cita = buscarPorId(citaId);
        cita.cancelar(usuarioModifId);
    }

    public void atenderCita(String citaId, String usuarioModifId) {
        Cita cita = buscarPorId(citaId);
        cita.atender(usuarioModifId);
    }

    public List<Cita> listarCitas() {
        return Collections.unmodifiableList(citas);
    }
}