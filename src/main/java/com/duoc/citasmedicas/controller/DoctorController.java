package com.duoc.citasmedicas.controller; // Declara que esta clase pertenece al paquete de controladores REST

import com.duoc.citasmedicas.entity.Doctor; // Importa la entidad que representa un doctor
import com.duoc.citasmedicas.service.DoctorService; // Importa la capa de servicio con la lógica de negocio de doctores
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
import org.springframework.web.bind.annotation.RestController; // Indica que es un controlador REST (JSON por defecto)

import java.util.List; // Tipo de colección ordenada para devolver listas

@RestController // Spring registra esta clase como bean y serializa las respuestas a JSON
@RequestMapping("/api/doctores") // Todas las rutas de este controlador empiezan por /api/doctores
public class DoctorController { // Clase pública que expone la API HTTP de doctores

    private static final Logger log = LoggerFactory.getLogger(DoctorController.class); // Logger para registrar eventos de la capa REST

    private final DoctorService doctorService; // Dependencia inmutable inyectada por el constructor

    public DoctorController(DoctorService doctorService) { // Constructor para inyección de dependencias
        this.doctorService = doctorService; // Asigna el servicio al campo de instancia
    }

    @GetMapping // GET /api/doctores — sin path adicional
    public List<Doctor> obtenerTodos() { // Devuelve todos los doctores del sistema
        log.debug("GET /api/doctores"); // Log DEBUG de la llamada
        return doctorService.obtenerTodos(); // Delega la consulta al servicio/repositorio
    }

    @GetMapping("/{id}") // GET /api/doctores/{id} — el id viene en la URL
    public Doctor obtenerPorId(@PathVariable Long id) { // id se toma del segmento {id}
        log.debug("GET /api/doctores/{}", id); // Log DEBUG con el ID recibido
        return doctorService.obtenerPorId(id); // El servicio lanza RecursoNoEncontradoException si no existe (lo captura el @ControllerAdvice)
    }

    @GetMapping("/especialidad/{especialidad}") // GET /api/doctores/especialidad/{especialidad} — filtra por especialidad médica
    public List<Doctor> obtenerPorEspecialidad(@PathVariable String especialidad) { // especialidad se toma de la URL
        log.debug("GET /api/doctores/especialidad/{}", especialidad); // Log DEBUG con el filtro
        return doctorService.obtenerPorEspecialidad(especialidad); // Delega al servicio; retorna lista (puede ser vacía)
    }

    @PostMapping // POST /api/doctores — registra un nuevo doctor
    public ResponseEntity<Doctor> crear(@Valid @RequestBody Doctor doctor) { // @Valid activa validaciones; @RequestBody deserializa el JSON
        log.info("POST /api/doctores - creando doctor '{}' {}", doctor.getNombre(), doctor.getApellido()); // Log INFO de creación
        Doctor creado = doctorService.crear(doctor); // Delega al servicio (persistencia + reglas)
        return ResponseEntity.status(HttpStatus.CREATED).body(creado); // "201 Created" + cuerpo con el doctor creado
    }

    @PutMapping("/{id}") // PUT /api/doctores/{id} — actualiza todos los datos de un doctor existente
    public Doctor actualizar(@PathVariable Long id, @Valid @RequestBody Doctor doctor) { // id por URL, datos por cuerpo JSON
        log.info("PUT /api/doctores/{}", id); // Log INFO de actualización
        return doctorService.actualizar(id, doctor); // Delega al servicio; lanza "404" si no existe
    }

    @DeleteMapping("/{id}") // DELETE /api/doctores/{id} — elimina un doctor por id
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // id por URL
        log.warn("DELETE /api/doctores/{}", id); // Log WARN (las eliminaciones se destacan)
        doctorService.eliminar(id); // Delega al servicio; lanza "404" si no existe
        return ResponseEntity.noContent().build(); // "204" No Content: operación exitosa, sin cuerpo
    }
}
