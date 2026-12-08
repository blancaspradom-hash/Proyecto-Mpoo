package com.clinica.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expediente extends EntidadAuditable {
    private final String pacienteId;
    private final String curp;
    private final String nss;
    private String tipoSangre;
    private final List<String> padecimientos;
    private final List<NotaClinica> notasClinicas;

    public Expediente(String id,
                      String pacienteId,
                      String curp,
                      String nss,
                      String tipoSangre,
                      String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("El ID del paciente es obligatorio para el expediente.");
        }
        if (curp == null || curp.isBlank()) {
            throw new IllegalArgumentException("El CURP es obligatorio.");
        }
        this.pacienteId = pacienteId.trim();
        this.curp = curp.trim().toUpperCase();
        this.nss = nss != null ? nss.trim() : "";
        this.tipoSangre = tipoSangre != null ? tipoSangre.trim().toUpperCase() : "NO ESPECIFICADO";
        this.padecimientos = new ArrayList<>();
        this.notasClinicas = new ArrayList<>();
    }

    public void agregarPadecimiento(String padecimiento, String usuarioModifId) {
        if (padecimiento == null || padecimiento.isBlank()) {
            throw new IllegalArgumentException("El padecimiento no puede estar vacío.");
        }
        String limpio = padecimiento.trim();
        if (!padecimientos.contains(limpio)) {
            padecimientos.add(limpio);
            registrarModificacion(usuarioModifId);
        }
    }

    public void agregarNotaClinica(String citaId,
                                  String medicoId,
                                  String diagnostico,
                                  String observaciones,
                                  String usuarioModifId) {
        if (diagnostico == null || diagnostico.isBlank()) {
            throw new IllegalArgumentException("El diagnóstico es obligatorio en una nota clínica.");
        }
        NotaClinica nota = new NotaClinica(citaId, medicoId, diagnostico.trim(), observaciones, LocalDateTime.now());
        notasClinicas.add(nota);
        registrarModificacion(usuarioModifId);
    }

    public void actualizarTipoSangre(String tipoSangre, String usuarioModifId) {
        if (tipoSangre == null || tipoSangre.isBlank()) {
            throw new IllegalArgumentException("El tipo de sangre no puede estar vacío.");
        }
        this.tipoSangre = tipoSangre.trim().toUpperCase();
        registrarModificacion(usuarioModifId);
    }

    public String getPacienteId() {
        return pacienteId;
    }

    public String getCurp() {
        return curp;
    }

    public String getNss() {
        return nss;
    }

    public String getTipoSangre() {
        return tipoSangre;
    }

    public List<String> getPadecimientos() {
        return Collections.unmodifiableList(padecimientos);
    }

    public List<NotaClinica> getNotasClinicas() {
        return Collections.unmodifiableList(notasClinicas);
    }

    public record NotaClinica(String citaId,
                              String medicoId,
                              String diagnostico,
                              String observaciones,
                              LocalDateTime fechaRegistro) {
        public NotaClinica {
            observaciones = observaciones != null ? observaciones.trim() : "";
        }
    }
}
