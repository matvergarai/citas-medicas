package com.duoc.citasmedicas.controller; // Paquete de controladores REST (capa de presentación / API HTTP)

import com.duoc.citasmedicas.entity.CitaMedica; // Entidad que representa una cita médica
import com.duoc.citasmedicas.service.CitaMedicaService; // Capa de servicio con la lógica de negocio de citas
import jakarta.validation.Valid; // Activa la validación automática del cuerpo de la petición según las anotaciones de la entidad
import org.slf4j.Logger; // Interfaz estándar de logging
import org.slf4j.LoggerFactory; // Fábrica para obtener un Logger vinculado a esta clase
import org.springframework.http.HttpStatus; // Enumeración de códigos HTTP (201 CREATED, 204 NO_CONTENT, etc.)
import org.springframework.http.ResponseEntity; // Permite devolver respuestas HTTP con cuerpo y código de estado
import org.springframework.web.bind.annotation.DeleteMapping; // Marca métodos que atienden peticiones HTTP DELETE
import org.springframework.web.bind.annotation.GetMapping; // Marca métodos que atienden peticiones HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Inyecta un segmento de la URL como parámetro
import org.springframework.web.bind.annotation.PostMapping; // Marca métodos que atienden peticiones HTTP POST
import org.springframework.web.bind.annotation.PutMapping; // Marca métodos que atienden peticiones HTTP PUT
import org.springframework.web.bind.annotation.RequestBody; // Deserializa el cuerpo JSON de la petición a un objeto Java
import org.springframework.web.bind.annotation.RequestMapping; // Define el prefijo común de la ruta del controlador
import org.springframework.web.bind.annotation.RestController; // Controlador REST: registra como bean y serializa respuestas a JSON

import java.util.List; // Tipo de colección ordenada para devolver listas
import java.util.Map; // Tipo de diccionario devuelto por los endpoints de disponibilidad

@RestController // Spring registra esta clase como bean y serializa las respuestas a JSON
@RequestMapping("/api/citas") // Todas las rutas empiezan por /api/citas
public class CitaMedicaController { // Clase pública que expone la API HTTP de citas médicas

    private static final Logger log = LoggerFactory.getLogger(CitaMedicaController.class); // Logger de la capa REST

    private final CitaMedicaService citaMedicaService; // Dependencia inmutable inyectada por el constructor

    public CitaMedicaController(CitaMedicaService citaMedicaService) { // Inyección por constructor
        this.citaMedicaService = citaMedicaService; // Asigna el servicio al campo de instancia
    }

    @GetMapping // GET /api/citas — todas las citas
    public List<CitaMedica> obtenerTodas() { // Devuelve todas las citas registradas
        log.debug("GET /api/citas"); // Log DEBUG
        return citaMedicaService.obtenerTodas(); // Delega al servicio
    }

    @GetMapping("/{id}") // GET /api/citas/{id} — detalle de una cita
    public CitaMedica obtenerPorId(@PathVariable Long id) { // id viene de la URL
        log.debug("GET /api/citas/{}", id); // Log DEBUG con el id buscado
        return citaMedicaService.obtenerPorId(id); // 404 si no existe (lo maneja el @ControllerAdvice)
    }

    @GetMapping("/doctor/{doctorId}") // GET /api/citas/doctor/{doctorId} — citas de un doctor
    public List<CitaMedica> obtenerPorDoctorId(@PathVariable Long doctorId) { // doctorId viene de la URL
        log.debug("GET /api/citas/doctor/{}", doctorId); // Log DEBUG
        return citaMedicaService.obtenerPorDoctorId(doctorId); // Delega al servicio
    }

    @GetMapping("/paciente/{pacienteId}") // GET /api/citas/paciente/{pacienteId} — citas de un paciente
    public List<CitaMedica> obtenerPorPacienteId(@PathVariable Long pacienteId) { // pacienteId viene de la URL
        log.debug("GET /api/citas/paciente/{}", pacienteId); // Log DEBUG
        return citaMedicaService.obtenerPorPacienteId(pacienteId); // Delega al servicio
    }

    @GetMapping("/estado/{estado}") // GET /api/citas/estado/{estado} — filtro por estado
    public List<CitaMedica> obtenerPorEstado(@PathVariable String estado) { // estado viene de la URL
        log.debug("GET /api/citas/estado/{}", estado); // Log DEBUG
        return citaMedicaService.obtenerPorEstado(estado); // Delega al servicio
    }

    @PostMapping // POST /api/citas — programa una nueva cita
    public ResponseEntity<CitaMedica> programarCita(@Valid @RequestBody CitaMedica cita) { // @Valid activa validaciones de la entidad
        log.info("POST /api/citas - programando cita para doctor={} paciente={}", // Log INFO con datos clave
                cita.getDoctorId(), cita.getPacienteId());
        CitaMedica nuevaCita = citaMedicaService.programarCita(cita); // Delega al servicio (aplica reglas de negocio)
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCita); // 201 Created + cuerpo con la cita programada
    }

    @PutMapping("/{id}") // PUT /api/citas/{id} — actualización completa de una cita
    public CitaMedica actualizar(@PathVariable Long id, @Valid @RequestBody CitaMedica cita) { // id por URL, datos por cuerpo
        log.info("PUT /api/citas/{}", id); // Log INFO de actualización
        return citaMedicaService.actualizar(id, cita); // Delega al servicio
    }

    @PutMapping("/{id}/cancelar") // PUT /api/citas/{id}/cancelar — cambia el estado a CANCELADA
    public CitaMedica cancelarCita(@PathVariable Long id) { // id por URL
        log.info("PUT /api/citas/{}/cancelar", id); // Log INFO
        return citaMedicaService.cancelarCita(id); // Delega al servicio (valida estado previo)
    }

    @DeleteMapping("/{id}") // DELETE /api/citas/{id} — elimina una cita físicamente
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // id por URL
        log.warn("DELETE /api/citas/{}", id); // Log WARN
        citaMedicaService.eliminar(id); // Delega al servicio; lanza 404 si no existe
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @GetMapping("/disponibilidad/{doctorId}") // GET /api/citas/disponibilidad/{doctorId} — resumen de disponibilidad
    public Map<String, Object> obtenerDisponibilidad(@PathVariable Long doctorId) { // doctorId por URL
        log.debug("GET /api/citas/disponibilidad/{}", doctorId); // Log DEBUG
        return citaMedicaService.obtenerDisponibilidad(doctorId); // Delega al servicio (lanza 404 si no existe)
    }

    @GetMapping("/disponibilidad/{doctorId}/fecha/{fecha}") // GET /api/citas/disponibilidad/{doctorId}/fecha/{fecha} — horarios libres en una fecha
    public Map<String, Object> obtenerDisponibilidadPorFecha(@PathVariable Long doctorId, @PathVariable String fecha) { // doctorId y fecha por URL
        log.debug("GET /api/citas/disponibilidad/{}/fecha/{}", doctorId, fecha); // Log DEBUG con ambos parámetros
        return citaMedicaService.obtenerDisponibilidadPorFecha(doctorId, fecha); // Delega al servicio
    }
}
