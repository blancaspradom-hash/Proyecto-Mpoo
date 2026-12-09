package com.clinica.service;

import com.clinica.model.AgendaMedico;
import com.clinica.model.Cita;
import com.clinica.model.EstadoCita;
import com.clinica.model.Receta;
import com.clinica.model.SolicitudEstudio;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public class AtencionClinicaService {
    private final CitaService citaService;
    private final List<AgendaMedico> agendas = new ArrayList<>();
    private final Map<String, Receta> recetasPorCita = new HashMap<>();
    private final List<SolicitudEstudio> solicitudesEstudio = new ArrayList<>();
    private final Map<String, Set<String>> padecimientosPorPaciente = new HashMap<>();
    private int secuenciaAgenda = 1;
    private int secuenciaReceta = 1;
    private int secuenciaEstudio = 1;

    public AtencionClinicaService(CitaService citaService) {
        if (citaService == null) {
            throw new IllegalArgumentException("El servicio de citas es obligatorio.");
        }
        this.citaService = citaService;
    }

    public AgendaMedico registrarBloqueAgenda(String id,
                                              String medicoId,
                                              String clinicaId,
                                              DayOfWeek diaSemana,
                                              LocalTime horaInicio,
                                              LocalTime horaFin,
                                              String usuarioCreacionId) {
        String agendaId = (id == null || id.isBlank())
                ? String.format("AGD-%04d", secuenciaAgenda++)
                : id.trim();
        AgendaMedico agenda = new AgendaMedico(
                agendaId,
                medicoId,
                clinicaId,
                diaSemana,
                horaInicio,
                horaFin,
                usuarioCreacionId
        );
        agendas.add(agenda);
        return agenda;
    }

    public Cita agendarCitaParaMedico(String medicoId,
                                     String pacienteId,
                                     LocalDate fecha,
                                     LocalTime hora,
                                     String motivo,
                                     String usuarioCreacionId) {
        if (medicoId == null || medicoId.isBlank()) {
            throw new IllegalArgumentException("El ID del medico es obligatorio.");
        }
        if (fecha == null || hora == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias.");
        }

        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);
        DayOfWeek dia = fecha.getDayOfWeek();

        for (AgendaMedico agenda : agendas) {
            if (agenda.isEstadoActivo()
                    && agenda.getMedicoId().equals(medicoId.trim())
                    && agenda.getDiaSemana() == dia
                    && agenda.cubreBloqueDeUnaHora(dia, hora)) {
                return citaService.agendarCita(agenda, pacienteId, fechaHora, motivo, usuarioCreacionId);
            }
        }
        throw new IllegalStateException("El medico no tiene agenda disponible para ese dia y hora.");
    }

    public Cita atenderCita(String citaId, String medicoId) {
        Cita cita = citaService.buscarPorId(citaId);
        if (medicoId == null || !cita.getMedicoId().equals(medicoId.trim())) {
            throw new IllegalArgumentException("La cita no pertenece al medico indicado.");
        }
        cita.atender(medicoId.trim());
        return cita;
    }

    public Receta emitirReceta(String citaId, String usuarioCreacionId) {
        String recetaId = String.format("REC-%04d", secuenciaReceta);
        Receta receta = crearReceta(recetaId, citaId, LocalDate.now(), "", usuarioCreacionId);
        secuenciaReceta++;
        return receta;
    }

    public Receta crearReceta(String recetaId,
                             String citaId,
                             LocalDate fecha,
                             String observaciones,
                             String usuarioCreacionId) {
        Cita cita = citaService.buscarPorId(citaId);
        if (cita.getEstado() != EstadoCita.ATENDIDA) {
            throw new IllegalStateException("Solo se puede emitir receta para una cita atendida.");
        }
        if (recetasPorCita.containsKey(cita.getId())) {
            throw new IllegalStateException("Ya existe una receta emitida para esta cita.");
        }
        Receta receta = new Receta(
                recetaId,
                cita.getId(),
                fecha != null ? fecha : LocalDate.now(),
                observaciones != null ? observaciones.trim() : "",
                usuarioCreacionId
        );
        recetasPorCita.put(cita.getId(), receta);
        return receta;
    }

    public void agregarMedicamentoAReceta(String citaId,
                                          String codigoMedicamento,
                                          String dosis,
                                          String frecuencia,
                                          int duracionDias) {
        Cita cita = citaService.buscarPorId(citaId);
        Receta receta = recetasPorCita.get(cita.getId());
        if (receta == null) {
            throw new NoSuchElementException("No existe receta registrada para la cita: " + cita.getId());
        }
        receta.agregarMedicamento(codigoMedicamento, dosis, frecuencia, duracionDias);
    }

    public void registrarPadecimiento(String pacienteId, String padecimiento) {
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El ID del paciente es obligatorio.");
        }
        if (padecimiento == null || padecimiento.isBlank()) {
            throw new IllegalArgumentException("El padecimiento es obligatorio.");
        }
        padecimientosPorPaciente
                .computeIfAbsent(pacienteId.trim(), k -> new HashSet<>())
                .add(padecimiento.trim());
    }

    public void asignarPadecimiento(String pacienteId, String padecimiento) {
        registrarPadecimiento(pacienteId, padecimiento);
    }

    public List<String> consultarPadecimientos(String pacienteId) {
        Set<String> set = padecimientosPorPaciente.get(pacienteId == null ? null : pacienteId.trim());
        if (set == null || set.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(set));
    }

    public List<String> obtenerPadecimientosDePaciente(String pacienteId) {
        return consultarPadecimientos(pacienteId);
    }

    public SolicitudEstudio solicitarEstudio(String citaId,
                                           String laboratorioId,
                                           String tipoEstudio,
                                           String indicaciones,
                                           String usuarioCreacionId) {
        Cita cita = citaService.buscarPorId(citaId);
        String id = String.format("EST-%04d", secuenciaEstudio++);
        SolicitudEstudio solicitud = new SolicitudEstudio(
                id,
                cita.getId(),
                laboratorioId,
                tipoEstudio,
                indicaciones,
                usuarioCreacionId
        );
        solicitudesEstudio.add(solicitud);
        return solicitud;
    }

    public List<AgendaMedico> listarAgendas() {
        return Collections.unmodifiableList(agendas);
    }

    public List<SolicitudEstudio> listarSolicitudesEstudio() {
        return Collections.unmodifiableList(solicitudesEstudio);
    }
}