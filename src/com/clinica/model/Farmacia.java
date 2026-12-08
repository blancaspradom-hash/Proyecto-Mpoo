package com.clinica.model;

import java.time.LocalTime;

public class Farmacia extends EntidadAuditable {
    private String nombre;
    private String direccion;
    private LocalTime horaApertura;
    private LocalTime horaCierre;
    private String numTelefono;

    public Farmacia(String id,
                    String nombre,
                    String direccion,
                    LocalTime horaApertura,
                    LocalTime horaCierre,
                    String numTelefono,
                    String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la farmacia es obligatorio.");
        }
        if (horaApertura == null || horaCierre == null || !horaCierre.isAfter(horaApertura)) {
            throw new IllegalArgumentException("El horario de apertura y cierre de la farmacia no es válido.");
        }
        this.nombre = nombre.trim();
        this.direccion = direccion != null ? direccion.trim() : "";
        this.horaApertura = horaApertura;
        this.horaCierre = horaCierre;
        this.numTelefono = numTelefono != null ? numTelefono.trim() : "";
    }

    public boolean estaAbierta(LocalTime hora) {
        return isEstadoActivo()
                && hora != null
                && !hora.isBefore(horaApertura)
                && !hora.isAfter(horaCierre);
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public String getNumTelefono() {
        return numTelefono;
    }
}
