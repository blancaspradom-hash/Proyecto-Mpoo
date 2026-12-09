package com.clinica.model;

import java.time.LocalDateTime;

public class Cita extends EntidadAuditable {
    private static final long DURACION_HORAS = 1L;

    private final String pacienteId;
    private final AgendaMedico agenda;
    private LocalDateTime fechaHora;
    private String motivo;
    private EstadoCita estado;

    public Cita(String id,
                String pacienteId,
                AgendaMedico agenda,
                LocalDateTime fechaHora,
                String motivo,
                String usuarioCreacionId) {
        super(id, usuarioCreacionId);

        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El ID del paciente es obligatorio.");
        }
        if (agenda == null) {
            throw new IllegalArgumentException("La agenda del médico es obligatoria.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora de la cita son obligatorias.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de la cita es obligatorio.");
        }
        if (!agenda.cubreBloqueDeUnaHora(fechaHora.getDayOfWeek(), fechaHora.toLocalTime())) {
            throw new IllegalArgumentException("El horario solicitado está fuera de la agenda del médico.");
        }

        this.pacienteId = pacienteId.trim();
        this.agenda = agenda;
        this.fechaHora = fechaHora;
        this.motivo = motivo.trim();
        this.estado = EstadoCita.AGENDADA;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHora.plusHours(DURACION_HORAS);
    }

    public boolean seEmpalmaCon(LocalDateTime otroInicio) {
        if (otroInicio == null || this.estado == EstadoCita.CANCELADA || !isEstadoActivo()) {
            return false;
        }
        LocalDateTime otroFin = otroInicio.plusHours(DURACION_HORAS);
        return this.fechaHora.isBefore(otroFin) && otroInicio.isBefore(getFechaHoraFin());
    }

    public void atender(String usuarioModifId) {
        if (this.estado != EstadoCita.AGENDADA) {
            throw new IllegalStateException("Solo se pueden atender citas en estado AGENDADA.");
        }
        this.estado = EstadoCita.ATENDIDA;
        registrarModificacion(usuarioModifId);
    }

    public void cancelar(String usuarioModifId) {
        if (this.estado != EstadoCita.AGENDADA) {
            throw new IllegalStateException("Solo se pueden cancelar citas en estado AGENDADA.");
        }
        this.estado = EstadoCita.CANCELADA;
        registrarModificacion(usuarioModifId);
    }

    public String getPacienteId() {
        return pacienteId;
    }

    public AgendaMedico getAgenda() {
        return agenda;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public String getMedicoId() {
        return agenda.getMedicoId();
    }
}