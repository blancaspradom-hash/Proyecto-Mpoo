
package com.clinica;

import com.clinica.model.Cita;
import com.clinica.model.Clinica;
import com.clinica.model.Enfermero;
import com.clinica.model.Expediente;
import com.clinica.model.Farmacia;
import com.clinica.model.Hospital;
import com.clinica.model.LaboratorioClinico;
import com.clinica.model.Medicamento;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.model.SolicitudEstudio;
import com.clinica.service.AtencionClinicaService;
import com.clinica.service.CitaService;
import com.clinica.service.HospitalService;
import com.clinica.service.InventarioService;
import com.clinica.service.RegistroUsuarioService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Hospital hospital = new Hospital("Hospital Central Universitario");
        HospitalService hospitalService = new HospitalService(hospital);
        RegistroUsuarioService registroService = new RegistroUsuarioService();
        CitaService citaService = new CitaService();
        AtencionClinicaService atencionService = new AtencionClinicaService(citaService);
        InventarioService inventarioService = new InventarioService();

        cargarDatosIniciales(hospital, registroService, atencionService, inventarioService);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean ejecutando = true;
            while (ejecutando && scanner.hasNextLine()) {
                imprimirMenu(hospital.getNombre());
                String opcion = scanner.nextLine().trim();

                try {
                    switch (opcion) {
                        case "1" -> registrarPacienteConsola(scanner, registroService, hospitalService);
                        case "2" -> registrarMedicoConsola(scanner, registroService, atencionService);
                        case "3" -> registrarEnfermeroConsola(scanner, registroService);
                        case "4" -> agendarCitaConsola(scanner, registroService, atencionService);
                        case "5" -> atenderCitaYRecetaConsola(scanner, citaService, atencionService, inventarioService, hospitalService);
                        case "6" -> cancelarCitaConsola(scanner, citaService);
                        case "7" -> consultarExpedienteConsola(scanner, hospitalService, atencionService);
                        case "8" -> gestionarInventarioConsola(scanner, inventarioService);
                        case "9" -> listarCatalogosYEstado(hospitalService, registroService, citaService, inventarioService);
                        case "10" -> solicitarEstudioConsola(scanner, atencionService, hospitalService);
                        case "0" -> {
                            ejecutando = false;
                            System.out.println("Saliendo del sistema...");
                        }
                        default -> System.out.println("Opción no válida. Intenta nuevamente.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("[ERROR DE VALIDACIÓN/REGLA DE NEGOCIO]: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("[ERROR DE FORMATO/ENTRADA]: " + e.getMessage());
                }
            }
        }
    }

    private static void imprimirMenu(String nombreHospital) {
        System.out.println("\n=== " + nombreHospital + " ===");
        System.out.println("1. Registrar paciente y abrir expediente");
        System.out.println("2. Registrar médico y bloque de agenda");
        System.out.println("3. Registrar enfermero");
        System.out.println("4. Agendar cita");
        System.out.println("5. Atender cita, asignar padecimiento y emitir receta");
        System.out.println("6. Cancelar cita");
        System.out.println("7. Consultar expediente clínico");
        System.out.println("8. Inventario de medicamentos (ver / surtir / dispensar)");
        System.out.println("9. Listar personas, citas e infraestructura");
        System.out.println("10. Solicitar estudio");
        System.out.println("0. Salir");
        System.out.print("Selecciona una opción: ");
    }

    private static void cargarDatosIniciales(Hospital hospital,
                                             RegistroUsuarioService registroService,
                                             AtencionClinicaService atencionService,
                                             InventarioService inventarioService) {
        Clinica clinica = new Clinica(
                "CL-1", "Clínica Centro", "Av. Reforma", "250", null,
                "Juárez", "Cuauhtémoc", "CDMX", "06600",
                LocalTime.of(7, 0), LocalTime.of(21, 0), "5550001122", "ADMIN"
        );
        hospital.agregarClinica(clinica);
        hospital.agregarFarmacia(new Farmacia(
                "FAR-1", "Farmacia Central", "Av. Reforma 252",
                LocalTime.of(8, 0), LocalTime.of(20, 0), "5550003344", "ADMIN"
        ));
        hospital.agregarLaboratorio(new LaboratorioClinico(
                "LAB-1", "Laboratorio Clínico Central", "Calle Londres 45", "5550005566", "ADMIN"
        ));
        hospital.registrarEspecialidad("Medicina General");
        hospital.registrarPadecimientoEnCatalogo("Hipertensión");
        hospital.registrarPadecimientoEnCatalogo("Diabetes Tipo 2");

        Paciente pac1 = registroService.registrarPaciente(
                "PAC-1", "María López", "maria.lopez@example.test", "5512345678",
                "José López - 5587654321", "ADMIN"
        );
        hospital.crearExpedienteSiNoExiste("EXP-1", pac1.getId(), "LOPM900101HDFRRL01", "9988776655", "O+", "ADMIN");

        Medico med1 = registroService.registrarMedico(
                "MED-1", "Carlos Ruiz", "carlos.ruiz@example.test", "5522334455",
                "CED-1001", "Medicina General", "ADMIN"
        );
        atencionService.registrarBloqueAgenda(
                "AG-1", med1.getId(), clinica.getId(),
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(14, 0), "ADMIN"
        );
        registroService.registrarEnfermero(
                "ENF-1", "Laura Díaz", "laura.diaz@example.test", "5533445566",
                "ENF-2001", "MATUTINO", "Triaje", "ADMIN"
        );

        inventarioService.registrarMedicamento(
                "MEDC-1", "PARA500", "Paracetamol 500mg", "Caja 20 tabletas", 25, 45.0, "ADMIN"
        );
        inventarioService.registrarMedicamento(
                "MEDC-2", "LOSA50", "Losartán 50mg", "Caja 30 tabletas", 15, 120.0, "ADMIN"
        );
    }

    private static void registrarPacienteConsola(Scanner sc,
                                                 RegistroUsuarioService registroService,
                                                 HospitalService hospitalService) {
        System.out.print("ID Paciente: ");
        String id = sc.nextLine();
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine();
        System.out.print("Correo: ");
        String correo = sc.nextLine();
        System.out.print("Teléfono: ");
        String tel = sc.nextLine();
        System.out.print("Contacto emergencia: ");
        String contacto = sc.nextLine();
        System.out.print("CURP: ");
        String curp = sc.nextLine();
        System.out.print("NSS: ");
        String nss = sc.nextLine();
        System.out.print("Tipo de sangre: ");
        String sangre = sc.nextLine();

        Paciente p = registroService.registrarPaciente(id, nombre, correo, tel, contacto, "RECEPCION");
        hospitalService.abrirOConsultarExpediente("EXP-" + id, p.getId(), curp, nss, sangre, "RECEPCION");
        System.out.println("Paciente registrado con usuario: " + p.getUsername() + " y expediente abierto.");
    }

    private static void registrarMedicoConsola(Scanner sc,
                                               RegistroUsuarioService registroService,
                                               AtencionClinicaService atencionService) {
        System.out.print("ID Médico: ");
        String id = sc.nextLine();
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine();
        System.out.print("Correo: ");
        String correo = sc.nextLine();
        System.out.print("Teléfono: ");
        String tel = sc.nextLine();
        System.out.print("Cédula profesional: ");
        String cedula = sc.nextLine();
        System.out.print("Especialidad: ");
        String esp = sc.nextLine();
        System.out.print("Día de agenda (ej. MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY): ");
        DayOfWeek dia = DayOfWeek.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Hora inicio (HH:mm): ");
        LocalTime inicio = LocalTime.parse(sc.nextLine().trim());
        System.out.print("Hora fin (HH:mm): ");
        LocalTime fin = LocalTime.parse(sc.nextLine().trim());

        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio.");
        }
        Medico m = registroService.registrarMedico(id, nombre, correo, tel, cedula, esp, "ADMIN");
        atencionService.registrarBloqueAgenda("AG-" + id, m.getId(), "CL-1", dia, inicio, fin, "ADMIN");
        System.out.println("Médico registrado (" + m.getUsername() + ") con bloque de agenda asignado.");
    }

    private static void registrarEnfermeroConsola(Scanner sc, RegistroUsuarioService registroService) {
        System.out.print("ID Enfermero: ");
        String id = sc.nextLine();
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine();
        System.out.print("Correo: ");
        String correo = sc.nextLine();
        System.out.print("Teléfono: ");
        String tel = sc.nextLine();
        System.out.print("Cédula: ");
        String cedula = sc.nextLine();
        System.out.print("Turno (MATUTINO/VESPERTINO/NOCTURNO): ");
        String turno = sc.nextLine();
        System.out.print("Área: ");
        String area = sc.nextLine();

        Enfermero e = registroService.registrarEnfermero(id, nombre, correo, tel, cedula, turno, area, "ADMIN");
        System.out.println("Enfermero registrado: " + e.getNombreCompleto() + " [" + e.getTurno() + "]");
    }

    private static void agendarCitaConsola(Scanner sc,
                                            RegistroUsuarioService registroService,
                                            AtencionClinicaService atencionService) {
        System.out.print("ID Paciente (ej. PAC-1): ");
        String pacId = sc.nextLine().trim();
        boolean pacienteActivo = registroService.listarPersonas().stream()
                .anyMatch(p -> p instanceof Paciente && p.isEstadoActivo() && p.getId().equals(pacId));
        if (!pacienteActivo) {
            throw new IllegalArgumentException("No se encontró un paciente activo con ese ID.");
        }

        System.out.print("ID Médico (ej. MED-1): ");
        String medId = sc.nextLine().trim();
        System.out.print("Fecha y hora (YYYY-MM-DDTHH:mm): ");
        LocalDateTime fechaHora = LocalDateTime.parse(sc.nextLine().trim());
        System.out.print("Motivo: ");
        String motivo = sc.nextLine();

        Cita cita = atencionService.agendarCitaParaMedico(
                medId, pacId, fechaHora.toLocalDate(), fechaHora.toLocalTime(), motivo, pacId
        );
        System.out.println("Cita agendada: " + cita.getId() + " | Estado: " + cita.getEstado());
    }

    private static void atenderCitaYRecetaConsola(Scanner sc,
                                                CitaService citaService,
                                                AtencionClinicaService atencionService,
                                                InventarioService inventarioService,
                                                HospitalService hospitalService) {
        System.out.print("ID Cita a atender: ");
        Cita cita = citaService.buscarPorId(sc.nextLine());
        Expediente expediente = hospitalService.consultarExpedientePorPaciente(cita.getPacienteId());

        System.out.print("ID Médico (ej. MED-1): ");
        String medId = sc.nextLine().trim();
        System.out.print("Diagnóstico: ");
        String diagnostico = sc.nextLine().trim();
        if (diagnostico.isEmpty()) {
            throw new IllegalArgumentException("El diagnóstico es obligatorio.");
        }
        System.out.print("Observaciones: ");
        String observaciones = sc.nextLine();
        System.out.print("Padecimiento a registrar (o dejar vacío): ");
        String padecimiento = sc.nextLine();

        atencionService.atenderCita(cita.getId(), medId);
        if (!padecimiento.isBlank()) {
            atencionService.asignarPadecimiento(cita.getPacienteId(), padecimiento);
            expediente.agregarPadecimiento(padecimiento, medId);
        }
        expediente.agregarNotaClinica(cita.getId(), medId, diagnostico, observaciones, medId);
        System.out.println("Cita atendida y expediente actualizado.");

        System.out.print("¿Emitir receta? (s/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("s")) {
            System.out.print("Código medicamento (ej. PARA500): ");
            Medicamento medicamento = inventarioService.buscarPorCodigo(sc.nextLine());
            System.out.print("Cantidad a dispensar: ");
            int cantidad = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Dosis: ");
            String dosis = sc.nextLine();
            System.out.print("Frecuencia: ");
            String frecuencia = sc.nextLine();
            System.out.print("Duración (días): ");
            int dias = Integer.parseInt(sc.nextLine().trim());

            if (cantidad <= 0 || dias <= 0) {
                throw new IllegalArgumentException("La cantidad y la duración deben ser mayores que cero.");
            }
            if (!medicamento.isEstadoActivo() || cantidad > medicamento.getStock()) {
                throw new IllegalStateException("El medicamento no está disponible en la cantidad solicitada.");
            }
            atencionService.crearReceta("REC-" + cita.getId(), cita.getId(), LocalDate.now(), observaciones, medId);
            atencionService.agregarMedicamentoAReceta(cita.getId(), medicamento.getCodigo(), dosis, frecuencia, dias);
            inventarioService.dispensar(medicamento.getCodigo(), cantidad, medId);
            System.out.println("Receta emitida y stock descontado.");
        }
    }

    private static void solicitarEstudioConsola(Scanner sc,
                                               AtencionClinicaService atencionService,
                                               HospitalService hospitalService) {
        System.out.print("ID Cita: ");
        String citaId = sc.nextLine().trim();
        System.out.print("ID Laboratorio (ej. LAB-1): ");
        String laboratorioId = sc.nextLine().trim();
        boolean laboratorioActivo = hospitalService.listarLaboratoriosDisponibles().stream()
                .anyMatch(laboratorio -> laboratorio.getId().equals(laboratorioId));
        if (!laboratorioActivo) {
            throw new IllegalArgumentException("No se encontró un laboratorio activo con ese ID.");
        }
        System.out.print("Tipo de estudio: ");
        String estudio = sc.nextLine();
        System.out.print("Indicaciones: ");
        String indicaciones = sc.nextLine();
        SolicitudEstudio solicitud = atencionService.solicitarEstudio(
                citaId, laboratorioId, estudio, indicaciones, "SISTEMA"
        );
        System.out.println("Estudio solicitado: " + solicitud.getId());
    }

    private static void cancelarCitaConsola(Scanner sc, CitaService citaService) {
        System.out.print("ID Cita a cancelar: ");
        String citaId = sc.nextLine();
        citaService.cancelarCita(citaId, "SISTEMA");
        System.out.println("Cita cancelada correctamente.");
    }

    private static void consultarExpedienteConsola(Scanner sc,
                                                 HospitalService hospitalService,
                                                 AtencionClinicaService atencionService) {
        System.out.print("ID Paciente (ej. PAC-1): ");
        String pacId = sc.nextLine();
        Expediente exp = hospitalService.consultarExpedientePorPaciente(pacId);
        System.out.println("--- Expediente Paciente: " + exp.getPacienteId() + " ---");
        System.out.println("CURP: " + exp.getCurp() + " | NSS: " + exp.getNss() + " | Sangre: " + exp.getTipoSangre());
        System.out.println("Padecimientos (expediente): " + exp.getPadecimientos());
        System.out.println("Padecimientos (servicio): " + atencionService.obtenerPadecimientosDePaciente(pacId));
        System.out.println("Notas clínicas:");
        for (Expediente.NotaClinica n : exp.getNotasClinicas()) {
            System.out.println("  * [" + n.fechaRegistro() + "] Cita " + n.citaId() + " | Dx: "
                    + n.diagnostico() + " | Obs: " + n.observaciones());
        }
    }

    private static void gestionarInventarioConsola(Scanner sc, InventarioService inventarioService) {
        System.out.println("a) Ver inventario | b) Surtir stock | c) Dispensar stock");
        String sub = sc.nextLine().trim().toLowerCase();
        switch (sub) {
            case "a" -> {
                for (Medicamento m : inventarioService.listarMedicamentos()) {
                    System.out.println("  - [" + m.getCodigo() + "] " + m.getNombre()
                            + " (" + m.getPresentacion() + ") | Stock: " + m.getStock()
                            + " | $" + m.getPrecioUnitario());
                }
            }
            case "b" -> {
                System.out.print("Código: ");
                String codSurtir = sc.nextLine();
                System.out.print("Cantidad a surtir: ");
                int cantSurtir = Integer.parseInt(sc.nextLine().trim());
                inventarioService.surtir(codSurtir, cantSurtir, "ALMACEN");
                System.out.println("Stock actualizado.");
            }
            case "c" -> {
                System.out.print("Código: ");
                String codDispensar = sc.nextLine();
                System.out.print("Cantidad a dispensar: ");
                int cantDispensar = Integer.parseInt(sc.nextLine().trim());
                inventarioService.dispensar(codDispensar, cantDispensar, "FARMACIA");
                System.out.println("Stock dispensado.");
            }
            default -> {
            }
        }
    }

    private static void listarCatalogosYEstado(HospitalService hospitalService,
                                               RegistroUsuarioService registroService,
                                               CitaService citaService,
                                               InventarioService inventarioService) {
        System.out.println("--- Personas registradas ---");
        registroService.listarPersonas().forEach(p ->
                System.out.println("  * [" + p.getRol() + "] " + p.getId() + " - " + p.getNombreCompleto()));

        System.out.println("--- Citas ---");
        citaService.listarCitas().forEach(c ->
                System.out.println("  * " + c.getId() + " | Pac: " + c.getPacienteId()
                        + " | Med: " + c.getAgenda().getMedicoId()
                        + " | " + c.getFechaHora() + " | " + c.getEstado()));

        System.out.println("--- Clínicas / Farmacias / Laboratorios ---");
        System.out.println("  Clínicas: " + hospitalService.listarClinicasDisponibles().size()
                + ", Farmacias: " + hospitalService.listarFarmaciasDisponibles().size()
                + ", Laboratorios: " + hospitalService.listarLaboratoriosDisponibles().size());

        System.out.println("--- Medicamentos ---");
        System.out.println("  Total registrados: " + inventarioService.listarMedicamentos().size());
    }
}