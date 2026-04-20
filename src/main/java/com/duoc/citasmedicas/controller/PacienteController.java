package com.duoc.citasmedicas.controller; // Declara que esta clase pertenece al paquete de controladores REST

import com.duoc.citasmedicas.entity.Paciente; // Importa la entidad que representa un paciente
import com.duoc.citasmedicas.service.PacienteService; // Importa la capa de servicio con la lógica de negocio de pacientes
import jakarta.validation.Valid; // Activa la validación automática del cuerpo de la petición según las anotaciones de la entidad
import org.slf4j.Logger; // Interfaz estándar de logging
import org.slf4j.LoggerFactory; // Fábrica para obtener un Logger vinculado a esta clase
import org.springframework.http.HttpStatus; // Enumeración de códigos HTTP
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
@RequestMapping("/api/pacientes") // Todas las rutas de este controlador empiezan por /api/pacientes
public class PacienteController { // Clase pública que expone la API HTTP de pacientes

    private static final Logger log = LoggerFactory.getLogger(PacienteController.class); // Logger de la capa REST

    private final PacienteService pacienteService; // Dependencia inmutable inyectada por el constructor

    public PacienteController(PacienteService pacienteService) { // Constructor para inyección de dependencias
        this.pacienteService = pacienteService; // Asigna el servicio al campo de instancia
    }

    @GetMapping // GET /api/pacientes — sin path adicional
    public List<Paciente> obtenerTodos() { // Devuelve todos los pacientes del sistema
        log.debug("GET /api/pacientes"); // Log DEBUG
        return pacienteService.obtenerTodos(); // Delega la consulta al servicio/repositorio
    }

    @GetMapping("/{id}") // GET /api/pacientes/{id} — el id viene en la URL
    public Paciente obtenerPorId(@PathVariable Long id) { // id se toma del segmento {id}
        log.debug("GET /api/pacientes/{}", id); // Log DEBUG con el ID recibido
        return pacienteService.obtenerPorId(id); // El servicio lanza 404 si no existe
    }

    @GetMapping("/rut/{rut}") // GET /api/pacientes/rut/{rut} — busca paciente por RUT chileno
    public Paciente buscarPorRut(@PathVariable String rut) { // rut se toma del segmento {rut}
        log.debug("GET /api/pacientes/rut/{}", rut); // Log DEBUG con el RUT recibido
        return pacienteService.buscarPorRut(rut); // El servicio lanza 404 si no existe
    }

    @PostMapping // POST /api/pacientes — registra un nuevo paciente
    public ResponseEntity<Paciente> crear(@Valid @RequestBody Paciente paciente) { // @Valid activa validaciones; @RequestBody deserializa
        log.info("POST /api/pacientes - creando paciente rut={}", paciente.getRut()); // Log INFO de creación
        Paciente creado = pacienteService.crear(paciente); // Delega al servicio (persistencia + validación de RUT único)
        return ResponseEntity.status(HttpStatus.CREATED).body(creado); // "201" Created + cuerpo del paciente creado
    }

    @PutMapping("/{id}") // PUT /api/pacientes/{id} — actualiza todos los datos de un paciente existente
    public Paciente actualizar(@PathVariable Long id, @Valid @RequestBody Paciente paciente) { // id por URL, datos por cuerpo JSON
        log.info("PUT /api/pacientes/{}", id); // Log INFO de actualización
        return pacienteService.actualizar(id, paciente); // Delega al servicio
    }

    @DeleteMapping("/{id}") // DELETE /api/pacientes/{id} — elimina un paciente por id
    public ResponseEntity<Void> eliminar(@PathVariable Long id) { // id por URL
        log.warn("DELETE /api/pacientes/{}", id); // Log WARN
        pacienteService.eliminar(id); // Delega al servicio; lanza "404" si no existe
        return ResponseEntity.noContent().build(); // "204" No Content: eliminación exitosa
    }
}
