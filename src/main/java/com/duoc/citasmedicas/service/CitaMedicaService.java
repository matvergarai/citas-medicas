package com.duoc.citasmedicas.service;

import com.duoc.citasmedicas.entity.CitaMedica;
import com.duoc.citasmedicas.entity.Doctor;
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException;
import com.duoc.citasmedicas.exception.ReglaNegocioException;
import com.duoc.citasmedicas.repository.CitaMedicaRepository;
import com.duoc.citasmedicas.repository.DoctorRepository;
import com.duoc.citasmedicas.repository.PacienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CitaMedicaService {

    private static final Logger log = LoggerFactory.getLogger(CitaMedicaService.class);

    /** Catálogo fijo de horarios de atención (cualquier hora fuera de esta lista se rechaza). */
    private static final List<String> HORARIOS_DISPONIBLES = List.of(
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
            "11:00", "11:30", "12:00", "12:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00"
    );

    private static final String ESTADO_PROGRAMADA = "PROGRAMADA";
    private static final String ESTADO_COMPLETADA = "COMPLETADA";
    private static final String ESTADO_CANCELADA = "CANCELADA";

    private final CitaMedicaRepository citaMedicaRepository;
    private final DoctorRepository doctorRepository;                                     // Validaciones cruzadas
    private final PacienteRepository pacienteRepository;                                 // Validaciones cruzadas

    public CitaMedicaService(CitaMedicaRepository citaMedicaRepository,
                             DoctorRepository doctorRepository,
                             PacienteRepository pacienteRepository) {
        this.citaMedicaRepository = citaMedicaRepository;
        this.doctorRepository = doctorRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> obtenerTodas() {
        log.info("Obteniendo listado completo de citas médicas");
        return citaMedicaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public CitaMedica obtenerPorId(Long id) {
        log.debug("Buscando cita con id={}", id);
        return citaMedicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> obtenerPorDoctorId(Long doctorId) {
        log.info("Buscando citas del doctor id={}", doctorId);
        return citaMedicaRepository.findByDoctorId(doctorId);
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> obtenerPorPacienteId(Long pacienteId) {
        log.info("Buscando citas del paciente id={}", pacienteId);
        return citaMedicaRepository.findByPacienteId(pacienteId);
    }

    @Transactional(readOnly = true)
    public List<CitaMedica> obtenerPorEstado(String estado) {
        log.info("Buscando citas con estado={}", estado);
        return citaMedicaRepository.findByEstadoIgnoreCase(estado);
    }

    @Transactional
    public CitaMedica programarCita(CitaMedica cita) {
        validarReglasProgramacion(cita);                                                 // Reglas no expresables con Bean Validation

        Doctor doctor = doctorRepository.findById(cita.getDoctorId())
                .orElseThrow(() -> new ReglaNegocioException("El doctor con ID " + cita.getDoctorId() + " no existe"));
        if (!doctor.isDisponible()) {
            throw new ReglaNegocioException("El doctor " + doctor.getNombre() + " " + doctor.getApellido()
                    + " no está disponible actualmente");
        }

        if (!pacienteRepository.existsById(cita.getPacienteId())) {
            throw new ReglaNegocioException("El paciente con ID " + cita.getPacienteId() + " no existe");
        }

        if (citaMedicaRepository.existsByDoctorIdAndFechaAndHoraAndEstado(               // Choque de agenda del doctor
                cita.getDoctorId(), cita.getFecha(), cita.getHora(), ESTADO_PROGRAMADA)) {
            throw new ReglaNegocioException("El doctor ya tiene una cita programada el "
                    + cita.getFecha() + " a las " + cita.getHora());
        }

        cita.setId(null);                                                                // El id lo asigna la secuencia Oracle
        cita.setEstado(ESTADO_PROGRAMADA);                                               // Estado inicial al programar
        CitaMedica guardada = citaMedicaRepository.save(cita);
        log.info("Cita programada id={}, doctor={}, paciente={}, fecha={} {}",
                guardada.getId(), guardada.getDoctorId(), guardada.getPacienteId(), guardada.getFecha(), guardada.getHora());
        return guardada;
    }

    @Transactional
    public CitaMedica actualizar(Long id, CitaMedica datosActualizados) {
        CitaMedica existente = citaMedicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));
        existente.setDoctorId(datosActualizados.getDoctorId());
        existente.setPacienteId(datosActualizados.getPacienteId());
        existente.setFecha(datosActualizados.getFecha());
        existente.setHora(datosActualizados.getHora());
        existente.setMotivo(datosActualizados.getMotivo());
        existente.setEstado(datosActualizados.getEstado());
        existente.setObservaciones(datosActualizados.getObservaciones());
        CitaMedica actualizada = citaMedicaRepository.save(existente);
        log.info("Cita actualizada id={}", actualizada.getId());
        return actualizada;
    }

    @Transactional
    public CitaMedica cancelarCita(Long id) {
        CitaMedica cita = citaMedicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

        if (ESTADO_CANCELADA.equals(cita.getEstado())) {
            throw new ReglaNegocioException("La cita ya se encuentra cancelada");
        }
        if (ESTADO_COMPLETADA.equals(cita.getEstado())) {
            throw new ReglaNegocioException("No se puede cancelar una cita que ya fue completada");
        }

        cita.setEstado(ESTADO_CANCELADA);
        CitaMedica cancelada = citaMedicaRepository.save(cita);
        log.warn("Cita cancelada id={}", id);
        return cancelada;
    }

    @Transactional
    public void eliminar(Long id) {                                                      // Borrado físico (distinto de cancelar)
        if (!citaMedicaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("La cita con ID " + id + " no existe");
        }
        citaMedicaRepository.deleteById(id);
        log.warn("Cita eliminada id={}", id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerDisponibilidad(Long doctorId) {                    // Resumen de citas programadas del doctor
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + doctorId + " no existe"));

        Map<String, Object> disponibilidad = new HashMap<>();
        disponibilidad.put("doctorId", doctorId);
        disponibilidad.put("nombreDoctor", doctor.getNombre() + " " + doctor.getApellido());
        disponibilidad.put("especialidad", doctor.getEspecialidad());
        disponibilidad.put("disponible", doctor.isDisponible());

        List<CitaMedica> citasDoctor = citaMedicaRepository.findByDoctorId(doctorId).stream()
                .filter(c -> ESTADO_PROGRAMADA.equals(c.getEstado()))
                .collect(Collectors.toList());
        disponibilidad.put("citasProgramadas", citasDoctor.size());
        disponibilidad.put("detalleCitas", citasDoctor);

        return disponibilidad;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerDisponibilidadPorFecha(Long doctorId, String fecha) { // Horas libres en una fecha concreta
        Doctor doc = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + doctorId + " no existe"));

        try {
            LocalDate.parse(fecha, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("Formato de fecha inválido. Use el formato YYYY-MM-DD");
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("doctorId", doctorId);
        resultado.put("nombreDoctor", doc.getNombre() + " " + doc.getApellido());
        resultado.put("especialidad", doc.getEspecialidad());
        resultado.put("consultorio", doc.getConsultorio());
        resultado.put("fecha", fecha);
        resultado.put("disponible", doc.isDisponible());

        List<CitaMedica> citasDelDia = citaMedicaRepository.findByDoctorIdAndFechaAndEstado(
                doctorId, fecha, ESTADO_PROGRAMADA);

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

    /** Reglas de negocio que complementan a Bean Validation: fecha futura y hora dentro del catálogo. */
    private void validarReglasProgramacion(CitaMedica cita) {
        if (cita.getFecha() != null) {
            try {
                LocalDate fechaCita = LocalDate.parse(cita.getFecha(), DateTimeFormatter.ISO_LOCAL_DATE);
                if (fechaCita.isBefore(LocalDate.now())) {
                    throw new ReglaNegocioException("La fecha de la cita no puede ser anterior a hoy");
                }
            } catch (DateTimeParseException e) {
                throw new ReglaNegocioException("Formato de fecha inválido. Use el formato YYYY-MM-DD");
            }
        }
        if (cita.getHora() != null && !HORARIOS_DISPONIBLES.contains(cita.getHora())) {
            throw new ReglaNegocioException("Hora no válida. Horarios permitidos: "
                    + String.join(", ", HORARIOS_DISPONIBLES));
        }
    }
}
