package com.clinica.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class AgendaMedico extends EntidadAuditable {
    private final String medicoId;
    private final String clinicaId;
    private DayOfWeek diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    public AgendaMedico(String id, String medicoId, String clinicaId,
                       DayOfWeek diaSemana, LocalTime horaInicio,
                       LocalTime horaFin, String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (medicoId == null || medicoId.isBlank()) {
            throw new IllegalArgumentException("El ID del médico es obligatorio.");
        }
        if (clinicaId == null || clinicaId.isBlank()) {
            throw new IllegalArgumentException("El ID de la clínica es obligatorio.");
        }

        this.medicoId = medicoId.trim();
        this.clinicaId = clinicaId.trim();
        establecerHorario(diaSemana, horaInicio, horaFin);
        registrarModificacion(usuarioCreacionId);
    }

    public void actualizarHorario(DayOfWeek diaSemana,
                                  LocalTime horaInicio,
                                  LocalTime horaFin,
                                  String usuarioModifId) {
        establecerHorario(diaSemana, horaInicio, horaFin);
        registrarModificacion(usuarioModifId);
    }

    private void establecerHorario(DayOfWeek diaSemana,
                                   LocalTime horaInicio,
                                   LocalTime horaFin) {
        if (diaSemana == null || horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException("Día y horas de agenda son obligatorios.");
        }
        if (!horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public boolean cubreBloqueDeUnaHora(DayOfWeek dia, LocalTime inicioCita) {
        if (!isEstadoActivo() || dia == null || inicioCita == null) {
            return false;
        }

        LocalTime finCita = inicioCita.plusHours(1);
        return this.diaSemana == dia
                && !inicioCita.isBefore(this.horaInicio)
                && finCita.isAfter(inicioCita)
                && !finCita.isAfter(this.horaFin);
    }

    public String getMedicoId() {
        return medicoId;
    }

    public String getClinicaId() {
        return clinicaId;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }
}