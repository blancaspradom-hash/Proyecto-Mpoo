package com.clinica.model;

import java.time.LocalTime;

public class Clinica extends EntidadAuditable {
    private String nombre;
    private String calle;
    private String numExt;
    private String numInt;
    private String colonia;
    private String alcaldia;
    private String estadoCiudad;
    private String cp;
    private LocalTime horaApertura;
    private LocalTime horaCierre;
    private String numTelefono;

    public Clinica(String id,
                   String nombre,
                   String calle,
                   String numExt,
                   String numInt,
                   String colonia,
                   String alcaldia,
                   String estadoCiudad,
                   String cp,
                   LocalTime horaApertura,
                   LocalTime horaCierre,
                   String numTelefono,
                   String usuarioCreacionId) {
        super(id, usuarioCreacionId);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la clínica es obligatorio.");
        }
        if (horaApertura == null || horaCierre == null || !horaCierre.isAfter(horaApertura)) {
            throw new IllegalArgumentException("El horario de apertura y cierre no es válido.");
        }
        this.nombre = nombre.trim();
        this.calle = calle != null ? calle.trim() : "";
        this.numExt = numExt != null ? numExt.trim() : "";
        this.numInt = numInt != null ? numInt.trim() : "";
        this.colonia = colonia != null ? colonia.trim() : "";
        this.alcaldia = alcaldia != null ? alcaldia.trim() : "";
        this.estadoCiudad = estadoCiudad != null ? estadoCiudad.trim() : "";
        this.cp = cp != null ? cp.trim() : "";
        this.horaApertura = horaApertura;
        this.horaCierre = horaCierre;
        this.numTelefono = numTelefono != null ? numTelefono.trim() : "";
    }

    public String getDireccionCompleta() {
        StringBuilder sb = new StringBuilder();
        sb.append(calle).append(" ").append(numExt);
        if (numInt != null && !numInt.isBlank()) {
            sb.append(", Int. ").append(numInt);
        }
        sb.append(", ").append(colonia)
                .append(", ").append(alcaldia)
                .append(", ").append(estadoCiudad)
                .append(", C.P. ").append(cp);
        return sb.toString();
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
