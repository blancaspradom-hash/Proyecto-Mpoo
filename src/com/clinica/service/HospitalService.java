package com.clinica.service;

import com.clinica.model.Clinica;
import com.clinica.model.Expediente;
import com.clinica.model.Farmacia;
import com.clinica.model.Hospital;
import com.clinica.model.LaboratorioClinico;
import java.util.List;

public class HospitalService {
    private final Hospital hospital;

    public HospitalService(Hospital hospital) {
        if (hospital == null) {
            throw new IllegalArgumentException("El hospital es obligatorio.");
        }
        this.hospital = hospital;
    }

    public List<Clinica> listarClinicasDisponibles() {
        return hospital.getClinicas().stream()
                .filter(Clinica::isEstadoActivo)
                .toList();
    }

    public List<Farmacia> listarFarmaciasDisponibles() {
        return hospital.getFarmacias().stream()
                .filter(Farmacia::isEstadoActivo)
                .toList();
    }

    public List<LaboratorioClinico> listarLaboratoriosDisponibles() {
        return hospital.getLaboratorios().stream()
                .filter(LaboratorioClinico::isEstadoActivo)
                .toList();
    }

    public Expediente abrirOConsultarExpediente(String expedienteId,
                                               String pacienteId,
                                               String curp,
                                               String nss,
                                               String tipoSangre,
                                               String usuarioCreacionId) {
        return hospital.crearExpedienteSiNoExiste(
                expedienteId, pacienteId, curp, nss, tipoSangre, usuarioCreacionId
        );
    }

    public Expediente consultarExpedientePorPaciente(String pacienteId) {
        return hospital.consultarExpediente(pacienteId);
    }
}
