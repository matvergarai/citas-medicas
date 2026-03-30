package com.duoc.citasmedicas.service;

import com.duoc.citasmedicas.entity.CitaMedica;
import com.duoc.citasmedicas.entity.Doctor;
import com.duoc.citasmedicas.repository.CitaMedicaRepository;
import com.duoc.citasmedicas.repository.DoctorRepository;
import com.duoc.citasmedicas.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CitaMedicaService {

    private static final List<String> HORARIOS_DISPONIBLES = List.of(
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
            "11:00", "11:30", "12:00", "12:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00"
    );

    private static final List<String> ESTADOS_VALIDOS = List.of("PROGRAMADA", "COMPLETADA", "CANCELADA");

    private final CitaMedicaRepository citaMedicaRepository;
    private final DoctorRepository doctorRepository;
    private final PacienteRepository pacienteRepository;

    public CitaMedicaService(CitaMedicaRepository citaMedicaRepository,
                             DoctorRepository doctorRepository,
                             PacienteRepository pacienteRepository) {
        this.citaMedicaRepository = citaMedicaRepository;
        this.doctorRepository = doctorRepository;
        this.pacienteRepository = pacienteRepository;
    }

    public List<CitaMedica> obtenerTodas() {
        return citaMedicaRepository.findAll();
    }

    public Optional<CitaMedica> obtenerPorId(Long id) {
        return citaMedicaRepository.findById(id);
    }

    public List<CitaMedica> obtenerPorDoctorId(Long doctorId) {
        return citaMedicaRepository.findByDoctorId(doctorId);
    }

    public List<CitaMedica> obtenerPorPacienteId(Long pacienteId) {
        return citaMedicaRepository.findByPacienteId(pacienteId);
    }

    public List<CitaMedica> obtenerPorEstado(String estado) {
        return citaMedicaRepository.findByEstado(estado);
    }

    // --- Programación de nuevas citas con validaciones ---

    public CitaMedica programarCita(CitaMedica cita) {
        List<String> errores = validarCita(cita);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }

        var doctor = doctorRepository.findById(cita.getDoctorId());
        if (doctor.isEmpty()) {
            throw new IllegalArgumentException("El doctor con ID " + cita.getDoctorId() + " no existe");
        }
        if (!doctor.get().isDisponible()) {
            throw new IllegalArgumentException("El doctor " + doctor.get().getNombre() + " " +
                    doctor.get().getApellido() + " no está disponible actualmente");
        }

        if (pacienteRepository.findById(cita.getPacienteId()).isEmpty()) {
            throw new IllegalArgumentException("El paciente con ID " + cita.getPacienteId() + " no existe");
        }

        if (citaMedicaRepository.existsByDoctorIdAndFechaAndHora(
                cita.getDoctorId(), cita.getFecha(), cita.getHora())) {
            throw new IllegalArgumentException("El doctor ya tiene una cita programada el " +
                    cita.getFecha() + " a las " + cita.getHora());
        }

        cita.setEstado("PROGRAMADA");
        return citaMedicaRepository.save(cita);
    }

    // --- Cancelación de citas ---

    public CitaMedica cancelarCita(Long id) {
        Optional<CitaMedica> citaOpt = citaMedicaRepository.findById(id);
        if (citaOpt.isEmpty()) {
            throw new IllegalArgumentException("La cita con ID " + id + " no existe");
        }

        CitaMedica cita = citaOpt.get();
        if (cita.getEstado().equals("CANCELADA")) {
            throw new IllegalArgumentException("La cita ya se encuentra cancelada");
        }
        if (cita.getEstado().equals("COMPLETADA")) {
            throw new IllegalArgumentException("No se puede cancelar una cita que ya fue completada");
        }

        cita.setEstado("CANCELADA");
        citaMedicaRepository.update(id, cita);
        return cita;
    }

    // --- Consulta de disponibilidad de horarios ---

    public Map<String, Object> obtenerDisponibilidad(Long doctorId) {
        Map<String, Object> disponibilidad = new HashMap<>();

        var doctor = doctorRepository.findById(doctorId);
        if (doctor.isPresent()) {
            disponibilidad.put("doctorId", doctorId);
            disponibilidad.put("nombreDoctor", doctor.get().getNombre() + " " + doctor.get().getApellido());
            disponibilidad.put("especialidad", doctor.get().getEspecialidad());
            disponibilidad.put("disponible", doctor.get().isDisponible());

            List<CitaMedica> citasDoctor = citaMedicaRepository.findByDoctorId(doctorId).stream()
                    .filter(cita -> cita.getEstado().equals("PROGRAMADA"))
                    .collect(Collectors.toList());
            disponibilidad.put("citasProgramadas", citasDoctor.size());
            disponibilidad.put("detalleCitas", citasDoctor);
        }

        return disponibilidad;
    }

    public Map<String, Object> obtenerDisponibilidadPorFecha(Long doctorId, String fecha) {
        Map<String, Object> resultado = new HashMap<>();

        var doctor = doctorRepository.findById(doctorId);
        if (doctor.isEmpty()) {
            throw new IllegalArgumentException("El doctor con ID " + doctorId + " no existe");
        }

        try {
            LocalDate.parse(fecha, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de fecha inválido. Use el formato YYYY-MM-DD");
        }

        Doctor doc = doctor.get();
        resultado.put("doctorId", doctorId);
        resultado.put("nombreDoctor", doc.getNombre() + " " + doc.getApellido());
        resultado.put("especialidad", doc.getEspecialidad());
        resultado.put("consultorio", doc.getConsultorio());
        resultado.put("fecha", fecha);
        resultado.put("disponible", doc.isDisponible());

        List<CitaMedica> citasDelDia = citaMedicaRepository.findByDoctorIdAndFecha(doctorId, fecha);

        Set<String> horasOcupadas = citasDelDia.stream()
                .map(CitaMedica::getHora)
                .collect(Collectors.toSet());

        List<String> horasLibres = HORARIOS_DISPONIBLES.stream()
                .filter(h -> !horasOcupadas.contains(h))
                .collect(Collectors.toList());

        resultado.put("horasOcupadas", horasOcupadas);
        resultado.put("horasDisponibles", horasLibres);
        resultado.put("totalHorasDisponibles", horasLibres.size());
        resultado.put("citasProgramadas", citasDelDia);

        return resultado;
    }

    // --- Validaciones ---

    private List<String> validarCita(CitaMedica cita) {
        List<String> errores = new ArrayList<>();

        if (cita.getDoctorId() == null) {
            errores.add("El ID del doctor es obligatorio");
        }
        if (cita.getPacienteId() == null) {
            errores.add("El ID del paciente es obligatorio");
        }
        if (cita.getFecha() == null || cita.getFecha().isBlank()) {
            errores.add("La fecha es obligatoria");
        } else {
            try {
                LocalDate fechaCita = LocalDate.parse(cita.getFecha(), DateTimeFormatter.ISO_LOCAL_DATE);
                if (fechaCita.isBefore(LocalDate.now())) {
                    errores.add("La fecha de la cita no puede ser anterior a hoy");
                }
            } catch (DateTimeParseException e) {
                errores.add("Formato de fecha inválido. Use el formato YYYY-MM-DD");
            }
        }
        if (cita.getHora() == null || cita.getHora().isBlank()) {
            errores.add("La hora es obligatoria");
        } else if (!HORARIOS_DISPONIBLES.contains(cita.getHora())) {
            errores.add("Hora no válida. Horarios permitidos: " + String.join(", ", HORARIOS_DISPONIBLES));
        }
        if (cita.getMotivo() == null || cita.getMotivo().isBlank()) {
            errores.add("El motivo de la cita es obligatorio");
        }

        return errores;
    }
}
