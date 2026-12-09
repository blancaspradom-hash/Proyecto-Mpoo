package com.clinica.service;

import com.clinica.model.Medicamento;
import java.util.ArrayList;
import java.util.List;

public class InventarioService {
    private final List<Medicamento> medicamentos = new ArrayList<>();

    public Medicamento registrarMedicamento(String id,
                                          String codigo,
                                          String nombre,
                                          String presentacion,
                                          int stockInicial,
                                          double precioUnitario,
                                          String usuarioCreacionId) {
        String codigoNormalizado = codigo != null ? codigo.trim().toUpperCase() : "";
        boolean duplicado = medicamentos.stream()
                .anyMatch(m -> m.getCodigo().equals(codigoNormalizado));
        if (duplicado) {
            throw new IllegalArgumentException("Ya existe un medicamento con el código: " + codigoNormalizado);
        }
        Medicamento med = new Medicamento(
                id, codigo, nombre, presentacion, stockInicial, precioUnitario, usuarioCreacionId
        );
        medicamentos.add(med);
        return med;
    }

    public void surtir(String codigo, int cantidad, String usuarioModifId) {
        buscarPorCodigo(codigo).surtirStock(cantidad, usuarioModifId);
    }

    public void dispensar(String codigo, int cantidad, String usuarioModifId) {
        buscarPorCodigo(codigo).dispensarStock(cantidad, usuarioModifId);
    }

    public Medicamento buscarPorCodigo(String codigo) {
        String normalizado = codigo != null ? codigo.trim().toUpperCase() : "";
        return medicamentos.stream()
                .filter(m -> m.getCodigo().equals(normalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Medicamento no encontrado: " + normalizado));
    }

        public List<Medicamento> listarMedicamentos() {
        return List.copyOf(medicamentos);
    }
}
