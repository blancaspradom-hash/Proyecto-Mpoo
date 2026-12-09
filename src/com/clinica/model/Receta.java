package com.clinica.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Receta extends EntidadAuditable {
    private final String citaId;
    private final LocalDate fechaEmision;
    private String indicacionesGenerales;
    private final List<DetalleReceta> detalles;

    public Receta(String id,
                  String citaId,
                  LocalDate fechaEmision,
                  String indicacionesGenerales,
                  String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (citaId == null || citaId.isBlank()) {
            throw new IllegalArgumentException("El ID de la cita es obligatorio.");
        }

        this.citaId = citaId.trim();
        this.fechaEmision = fechaEmision != null ? fechaEmision : LocalDate.now();
        this.indicacionesGenerales = indicacionesGenerales != null ? indicacionesGenerales.trim() : "";
        this.detalles = new ArrayList<>();
    }

    public void agregarMedicamento(String medicamentoId,
                                   String dosis,
                                   String frecuencia,
                                   int duracionDias) {
        if (medicamentoId == null || medicamentoId.isBlank()) {
            throw new IllegalArgumentException("El medicamento es obligatorio.");
        }
        if (duracionDias <= 0) {
            throw new IllegalArgumentException("La duración en días debe ser mayor a cero.");
        }

        DetalleReceta nuevo = new DetalleReceta(medicamentoId.trim(), dosis, frecuencia, duracionDias);
        for (DetalleReceta detalle : detalles) {
            if (detalle.getMedicamentoId().equals(nuevo.getMedicamentoId())) {
                throw new IllegalArgumentException("El medicamento ya está registrado en esta receta.");
            }
        }

        detalles.add(nuevo);
    }

    public String getCitaId() {
        return citaId;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public String getIndicacionesGenerales() {
        return indicacionesGenerales;
    }

    public List<DetalleReceta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public static class DetalleReceta {
        private final String medicamentoId;
        private final String dosis;
        private final String frecuencia;
        private final int duracionDias;

        public DetalleReceta(String medicamentoId, String dosis, String frecuencia, int duracionDias) {
            this.medicamentoId = medicamentoId;
            this.dosis = dosis != null ? dosis.trim() : "";
            this.frecuencia = frecuencia != null ? frecuencia.trim() : "";
            this.duracionDias = duracionDias;
        }

        public String getMedicamentoId() {
            return medicamentoId;
        }

        public String getDosis() {
            return dosis;
        }

        public String getFrecuencia() {
            return frecuencia;
        }

        public int getDuracionDias() {
            return duracionDias;
        }
    }
}