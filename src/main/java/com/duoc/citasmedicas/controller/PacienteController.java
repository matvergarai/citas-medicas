package com.duoc.citasmedicas.controller; // Declara que esta clase pertenece al paquete de controladores REST

import com.duoc.citasmedicas.entity.Paciente; // Importa la entidad que representa un paciente
import com.duoc.citasmedicas.service.PacienteService; // Importa la capa de servicio con la lógica de negocio de pacientes
import org.springframework.http.ResponseEntity; // Permite devolver respuestas HTTP con cuerpo y código de estado
import org.springframework.web.bind.annotation.GetMapping; // Marca métodos que atienden peticiones HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Inyecta un segmento de la URL como parámetro
import org.springframework.web.bind.annotation.RequestMapping; // Define el prefijo común de la ruta del controlador
import org.springframework.web.bind.annotation.RestController; // Indica que es un controlador REST (JSON por defecto)

import java.util.List; // Tipo de colección ordenada para devolver listas

@RestController // Spring registra esta clase como bean y serializa las respuestas a JSON
@RequestMapping("/api/pacientes") // Todas las rutas de este controlador empiezan por /api/pacientes
public class PacienteController { // Clase pública que expone la API HTTP de pacientes

    private final PacienteService pacienteService; // Dependencia inmutable inyectada por el constructor

    public PacienteController(PacienteService pacienteService) { // Constructor para inyección de dependencias
        this.pacienteService = pacienteService; // Asigna el servicio al campo de instancia
    }

    @GetMapping // GET /api/pacientes — sin path adicional
    public List<Paciente> obtenerTodos() { // Devuelve todos los pacientes del sistema
        return pacienteService.obtenerTodos(); // Delega la consulta al servicio/repositorio
    }

    @GetMapping("/{id}") // GET /api/pacientes/{id} — el id viene en la URL
    public ResponseEntity<Paciente> obtenerPorId(@PathVariable Long id) { // id se toma del segmento {id}
        return pacienteService.obtenerPorId(id) // Busca el paciente por clave primaria (devuelve Optional)
                .map(ResponseEntity::ok) // Si existe: HTTP 200 con el cuerpo Paciente
                .orElse(ResponseEntity.notFound().build()); // Si no existe: HTTP 404 sin cuerpo
    }

    @GetMapping("/rut/{rut}") // GET /api/pacientes/rut/{rut} — busca paciente por RUT chileno
    public ResponseEntity<Paciente> buscarPorRut(@PathVariable String rut) { // rut se toma del segmento {rut}
        return pacienteService.buscarPorRut(rut) // Busca el paciente por RUT (devuelve Optional)
                .map(ResponseEntity::ok) // Si existe: HTTP 200 con el cuerpo Paciente
                .orElse(ResponseEntity.notFound().build()); // Si no existe: HTTP 404 sin cuerpo
    }
}
