package com.duoc.citasmedicas.service; // Capa de lógica de negocio: coordina reglas de negocio y repositorios

import com.duoc.citasmedicas.entity.CitaMedica; // Entidad principal gestionada por este servicio
import com.duoc.citasmedicas.entity.Doctor; // Entidad de apoyo: se consulta para validar existencia y disponibilidad
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException; // Excepción propia para errores 404
import com.duoc.citasmedicas.exception.ReglaNegocioException; // Excepción propia para errores 400 (regla de negocio)
import com.duoc.citasmedicas.repository.CitaMedicaRepository; // Repositorio JPA de citas médicas
import com.duoc.citasmedicas.repository.DoctorRepository; // Repositorio JPA de doctores
import com.duoc.citasmedicas.repository.PacienteRepository; // Repositorio JPA de pacientes
import org.slf4j.Logger; // Interfaz estándar de logging en el ecosistema Spring
import org.slf4j.LoggerFactory; // Fábrica para obtener un Logger vinculado a esta clase
import org.springframework.stereotype.Service; // Registra el bean como componente @Service en el contenedor Spring
import org.springframework.transaction.annotation.Transactional; // Permite envolver métodos en una transacción (rollback automático ante excepciones)

import java.time.LocalDate; // Tipo inmutable para fechas sin zona horaria (validación y comparaciones)
import java.time.format.DateTimeFormatter; // Formateador ISO para parsear fechas yyyy-MM-dd
import java.time.format.DateTimeParseException; // Excepción lanzada si la fecha recibida no respeta el formato
import java.util.HashMap; // Mapa mutable usado para construir las respuestas de disponibilidad
import java.util.List; // Colección devuelta por los listados
import java.util.Map; // Interfaz de mapa devuelta para los endpoints de disponibilidad
import java.util.Set; // Conjunto (sin duplicados) de horas ocupadas en una fecha dada
import java.util.stream.Collectors; // Utilidades para reducir streams a colecciones

@Service // Spring inyecta esta clase donde se declare CitaMedicaService en el constructor
public class CitaMedicaService { // Fachada de negocio usada por CitaMedicaController

    private static final Logger log = LoggerFactory.getLogger(CitaMedicaService.class); // Logger estático para registrar eventos y errores

    private static final List<String> HORARIOS_DISPONIBLES = List.of( // Conjunto fijo de horas en que los doctores pueden atender
            "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
            "11:00", "11:30", "12:00", "12:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00"
    );

    private static final String ESTADO_PROGRAMADA = "PROGRAMADA"; // Constante para evitar strings mágicos en el código
    private static final String ESTADO_COMPLETADA = "COMPLETADA"; // Constante para evitar strings mágicos
    private static final String ESTADO_CANCELADA = "CANCELADA"; // Constante para evitar strings mágicos

    private final CitaMedicaRepository citaMedicaRepository; // Repositorio JPA de citas
    private final DoctorRepository doctorRepository; // Repositorio JPA de doctores (para validaciones cruzadas)
    private final PacienteRepository pacienteRepository; // Repositorio JPA de pacientes (para validaciones cruzadas)

    public CitaMedicaService(CitaMedicaRepository citaMedicaRepository, // Inyección por constructor de los tres repositorios
                             DoctorRepository doctorRepository,
                             PacienteRepository pacienteRepository) {
        this.citaMedicaRepository = citaMedicaRepository; // Asigna el repositorio de citas
        this.doctorRepository = doctorRepository; // Asigna el repositorio de doctores
        this.pacienteRepository = pacienteRepository; // Asigna el repositorio de pacientes
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public List<CitaMedica> obtenerTodas() { // Caso de uso: listar todas las citas registradas
        log.info("Obteniendo listado completo de citas médicas"); // Log INFO de la operación
        return citaMedicaRepository.findAll(); // SELECT * FROM CITA_MEDICA
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public CitaMedica obtenerPorId(Long id) { // Caso de uso: detalle de una cita por ID
        log.debug("Buscando cita con id={}", id); // Log DEBUG con el ID buscado
        return citaMedicaRepository.findById(id) // Busca por PK
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe")); // 404 si no existe
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public List<CitaMedica> obtenerPorDoctorId(Long doctorId) { // Caso de uso: todas las citas de un doctor
        log.info("Buscando citas del doctor id={}", doctorId); // Log INFO con el filtro
        return citaMedicaRepository.findByDoctorId(doctorId); // Derivación de consulta de Spring Data
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public List<CitaMedica> obtenerPorPacienteId(Long pacienteId) { // Caso de uso: todas las citas de un paciente
        log.info("Buscando citas del paciente id={}", pacienteId); // Log INFO con el filtro
        return citaMedicaRepository.findByPacienteId(pacienteId); // Derivación de consulta de Spring Data
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public List<CitaMedica> obtenerPorEstado(String estado) { // Caso de uso: filtrar citas por estado
        log.info("Buscando citas con estado={}", estado); // Log INFO con el estado filtrado
        return citaMedicaRepository.findByEstadoIgnoreCase(estado); // Derivación de consulta sin distinguir mayúsculas
    }

    @Transactional // Operación transaccional de escritura
    public CitaMedica programarCita(CitaMedica cita) { // Caso de uso: crear una nueva cita aplicando reglas de negocio
        validarReglasProgramacion(cita); // Ejecuta todas las validaciones de negocio antes de persistir

        Doctor doctor = doctorRepository.findById(cita.getDoctorId()) // Verifica existencia del doctor
                .orElseThrow(() -> new ReglaNegocioException("El doctor con ID " + cita.getDoctorId() + " no existe")); // 400 si no existe
        if (!doctor.isDisponible()) { // Verifica que el doctor esté marcado como disponible
            throw new ReglaNegocioException("El doctor " + doctor.getNombre() + " " + doctor.getApellido() // Mensaje específico
                    + " no está disponible actualmente"); // Concatena apellido
        }

        if (!pacienteRepository.existsById(cita.getPacienteId())) { // Verifica existencia del paciente
            throw new ReglaNegocioException("El paciente con ID " + cita.getPacienteId() + " no existe"); // 400 si no existe
        }

        if (citaMedicaRepository.existsByDoctorIdAndFechaAndHoraAndEstado( // Verifica que no haya choque de agenda
                cita.getDoctorId(), cita.getFecha(), cita.getHora(), ESTADO_PROGRAMADA)) {
            throw new ReglaNegocioException("El doctor ya tiene una cita programada el " // Mensaje de choque
                    + cita.getFecha() + " a las " + cita.getHora()); // Fecha y hora del conflicto
        }

        cita.setId(null); // Asegura que la secuencia Oracle genere el ID
        cita.setEstado(ESTADO_PROGRAMADA); // Estado inicial por defecto al programar
        CitaMedica guardada = citaMedicaRepository.save(cita); // INSERT en CITA_MEDICA
        log.info("Cita programada id={}, doctor={}, paciente={}, fecha={} {}", // Log INFO con metadatos de la cita
                guardada.getId(), guardada.getDoctorId(), guardada.getPacienteId(), guardada.getFecha(), guardada.getHora());
        return guardada; // Retorna la entidad persistida con ID asignado
    }

    @Transactional // Operación transaccional de escritura (actualización completa)
    public CitaMedica actualizar(Long id, CitaMedica datosActualizados) { // Caso de uso: modificar una cita existente
        CitaMedica existente = citaMedicaRepository.findById(id) // Busca la cita actual
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe")); // 404 si no existe
        existente.setDoctorId(datosActualizados.getDoctorId()); // Actualiza el doctor asociado
        existente.setPacienteId(datosActualizados.getPacienteId()); // Actualiza el paciente asociado
        existente.setFecha(datosActualizados.getFecha()); // Actualiza la fecha programada
        existente.setHora(datosActualizados.getHora()); // Actualiza la hora programada
        existente.setMotivo(datosActualizados.getMotivo()); // Actualiza el motivo de la consulta
        existente.setEstado(datosActualizados.getEstado()); // Actualiza el estado (PROGRAMADA, COMPLETADA, CANCELADA)
        existente.setObservaciones(datosActualizados.getObservaciones()); // Actualiza las observaciones
        CitaMedica actualizada = citaMedicaRepository.save(existente); // UPDATE sobre la fila existente
        log.info("Cita actualizada id={}", actualizada.getId()); // Log INFO
        return actualizada; // Retorna la entidad ya actualizada
    }

    @Transactional // Operación transaccional de escritura (cambio de estado)
    public CitaMedica cancelarCita(Long id) { // Caso de uso: marcar una cita como CANCELADA
        CitaMedica cita = citaMedicaRepository.findById(id) // Busca la cita a cancelar
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe")); // 404 si no existe

        if (ESTADO_CANCELADA.equals(cita.getEstado())) { // Evita cancelar dos veces
            throw new ReglaNegocioException("La cita ya se encuentra cancelada"); // 400
        }
        if (ESTADO_COMPLETADA.equals(cita.getEstado())) { // No se puede cancelar una cita ya atendida
            throw new ReglaNegocioException("No se puede cancelar una cita que ya fue completada"); // 400
        }

        cita.setEstado(ESTADO_CANCELADA); // Cambia el estado a CANCELADA
        CitaMedica cancelada = citaMedicaRepository.save(cita); // Hibernate genera el UPDATE
        log.warn("Cita cancelada id={}", id); // Log WARN: el cambio de estado a CANCELADA merece visibilidad
        return cancelada; // Retorna la cita ya cancelada
    }

    @Transactional // Operación transaccional de escritura (eliminación)
    public void eliminar(Long id) { // Caso de uso: borrar físicamente una cita (no confundir con cancelar)
        if (!citaMedicaRepository.existsById(id)) { // Verifica existencia antes de eliminar
            throw new RecursoNoEncontradoException("La cita con ID " + id + " no existe"); // 404 si no existe
        }
        citaMedicaRepository.deleteById(id); // DELETE FROM CITA_MEDICA WHERE ID = ?
        log.warn("Cita eliminada id={}", id); // Log WARN
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public Map<String, Object> obtenerDisponibilidad(Long doctorId) { // Resumen: cuántas citas programadas tiene un doctor
        Doctor doctor = doctorRepository.findById(doctorId) // Busca el doctor
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + doctorId + " no existe")); // 404 si no existe

        Map<String, Object> disponibilidad = new HashMap<>(); // Mapa con la respuesta enriquecida
        disponibilidad.put("doctorId", doctorId); // ID del doctor consultado
        disponibilidad.put("nombreDoctor", doctor.getNombre() + " " + doctor.getApellido()); // Nombre completo
        disponibilidad.put("especialidad", doctor.getEspecialidad()); // Especialidad médica
        disponibilidad.put("disponible", doctor.isDisponible()); // Flag de disponibilidad general

        List<CitaMedica> citasDoctor = citaMedicaRepository.findByDoctorId(doctorId).stream() // Todas las citas del doctor
                .filter(c -> ESTADO_PROGRAMADA.equals(c.getEstado())) // Solo las que están programadas
                .collect(Collectors.toList()); // Las recopila en una lista
        disponibilidad.put("citasProgramadas", citasDoctor.size()); // Cantidad de citas pendientes
        disponibilidad.put("detalleCitas", citasDoctor); // Lista con el detalle de cada una

        return disponibilidad; // Retorna el mapa que será serializado a JSON
    }

    @Transactional(readOnly = true) // Operación de solo lectura
    public Map<String, Object> obtenerDisponibilidadPorFecha(Long doctorId, String fecha) { // Horas libres de un doctor en un día
        Doctor doc = doctorRepository.findById(doctorId) // Verifica existencia del doctor
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + doctorId + " no existe")); // 404 si no existe

        try {
            LocalDate.parse(fecha, DateTimeFormatter.ISO_LOCAL_DATE); // Valida que la fecha tenga formato yyyy-MM-dd
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("Formato de fecha inválido. Use el formato YYYY-MM-DD"); // 400 por formato incorrecto
        }

        Map<String, Object> resultado = new HashMap<>(); // Mapa con la respuesta enriquecida
        resultado.put("doctorId", doctorId); // ID consultado
        resultado.put("nombreDoctor", doc.getNombre() + " " + doc.getApellido()); // Nombre completo
        resultado.put("especialidad", doc.getEspecialidad()); // Especialidad médica
        resultado.put("consultorio", doc.getConsultorio()); // Consultorio asignado
        resultado.put("fecha", fecha); // Fecha consultada
        resultado.put("disponible", doc.isDisponible()); // Flag global de disponibilidad

        List<CitaMedica> citasDelDia = citaMedicaRepository.findByDoctorIdAndFechaAndEstado( // Citas ya tomadas en ese día
                doctorId, fecha, ESTADO_PROGRAMADA);

        Set<String> horasOcupadas = citasDelDia.stream() // Convierte la lista en stream
                .map(CitaMedica::getHora) // Extrae solo la hora de cada cita
                .collect(Collectors.toSet()); // Guarda en Set para búsquedas O(1)

        List<String> horasLibres = HORARIOS_DISPONIBLES.stream() // Recorre todos los horarios del día
                .filter(h -> !horasOcupadas.contains(h)) // Conserva las horas que NO están ocupadas
                .collect(Collectors.toList()); // Las recopila en una lista

        resultado.put("horasOcupadas", horasOcupadas); // Horas no disponibles
        resultado.put("horasDisponibles", horasLibres); // Horas disponibles para agendar
        resultado.put("totalHorasDisponibles", horasLibres.size()); // Total de cupos libres
        resultado.put("citasProgramadas", citasDelDia); // Detalle de las citas existentes

        return resultado; // Retorna el mapa que será serializado a JSON
    }

    // --- Validaciones de negocio (complementan las de Bean Validation que vienen en la entidad) ---

    private void validarReglasProgramacion(CitaMedica cita) { // Reúne reglas que no se pueden expresar con anotaciones
        if (cita.getFecha() != null) { // Si la fecha viene, valida que sea futura
            try {
                LocalDate fechaCita = LocalDate.parse(cita.getFecha(), DateTimeFormatter.ISO_LOCAL_DATE); // Parsea la fecha
                if (fechaCita.isBefore(LocalDate.now())) { // Verifica que no sea anterior al día actual
                    throw new ReglaNegocioException("La fecha de la cita no puede ser anterior a hoy"); // 400
                }
            } catch (DateTimeParseException e) {
                throw new ReglaNegocioException("Formato de fecha inválido. Use el formato YYYY-MM-DD"); // 400
            }
        }
        if (cita.getHora() != null && !HORARIOS_DISPONIBLES.contains(cita.getHora())) { // Hora debe estar en el catálogo permitido
            throw new ReglaNegocioException("Hora no válida. Horarios permitidos: " // 400
                    + String.join(", ", HORARIOS_DISPONIBLES)); // Lista de horarios válidos para ayudar al usuario
        }
    }
}
