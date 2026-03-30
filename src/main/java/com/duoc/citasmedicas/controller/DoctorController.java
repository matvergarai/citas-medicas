package com.duoc.citasmedicas.controller; // Declara que esta clase pertenece al paquete de controladores REST

import com.duoc.citasmedicas.entity.Doctor; // Importa la entidad que representa un doctor
import com.duoc.citasmedicas.service.DoctorService; // Importa la capa de servicio con la lógica de negocio de doctores
import org.springframework.http.ResponseEntity; // Permite devolver respuestas HTTP con cuerpo y código de estado
import org.springframework.web.bind.annotation.GetMapping; // Marca métodos que atienden peticiones HTTP GET
import org.springframework.web.bind.annotation.PathVariable; // Inyecta un segmento de la URL como parámetro
import org.springframework.web.bind.annotation.RequestMapping; // Define el prefijo común de la ruta del controlador
import org.springframework.web.bind.annotation.RestController; // Indica que es un controlador REST (JSON por defecto)

import java.util.List; // Tipo de colección ordenada para devolver listas

@RestController // Spring registra esta clase como bean y serializa las respuestas a JSON
@RequestMapping("/api/doctores") // Todas las rutas de este controlador empiezan por /api/doctores
public class DoctorController { // Clase pública que expone la API HTTP de doctores

    private final DoctorService doctorService; // Dependencia inmutable inyectada por el constructor

    public DoctorController(DoctorService doctorService) { // Constructor para inyección de dependencias
        this.doctorService = doctorService; // Asigna el servicio al campo de instancia
    }

    @GetMapping // GET /api/doctores — sin path adicional
    public List<Doctor> obtenerTodos() { // Devuelve todos los doctores del sistema
        return doctorService.obtenerTodos(); // Delega la consulta al servicio/repositorio
    }

    @GetMapping("/{id}") // GET /api/doctores/{id} — el id viene en la URL
    public ResponseEntity<Doctor> obtenerPorId(@PathVariable Long id) { // id se toma del segmento {id}
        return doctorService.obtenerPorId(id) // Busca el doctor por clave primaria (devuelve Optional)
                .map(ResponseEntity::ok) // Si existe: HTTP 200 con el cuerpo Doctor
                .orElse(ResponseEntity.notFound().build()); // Si no existe: HTTP 404 sin cuerpo
    }

    @GetMapping("/especialidad/{especialidad}") // GET /api/doctores/especialidad/{especialidad} — filtra por especialidad médica
    public List<Doctor> obtenerPorEspecialidad(@PathVariable String especialidad) { // especialidad se toma de la URL
        return doctorService.obtenerPorEspecialidad(especialidad); // Delega al servicio; retorna lista (puede ser vacía)
    }
}
