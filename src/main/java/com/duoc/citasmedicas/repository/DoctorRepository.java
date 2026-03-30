package com.duoc.citasmedicas.repository; // Paquete de la capa de acceso a datos (repositorio de doctores)

import com.duoc.citasmedicas.entity.Doctor; // Modelo que persiste/consulta este repositorio
import jakarta.annotation.PostConstruct; // Marca un método a ejecutar tras construir el bean de Spring
import org.springframework.stereotype.Repository; // Registra la clase como componente de persistencia en el contexto Spring

import java.util.ArrayList; // Lista redimensionable para almacenar los doctores en memoria
import java.util.List; // Interfaz de colección ordenada devuelta por findAll
import java.util.Optional; // Contenedor que puede tener o no un Doctor (evita null en findById)
import java.util.stream.Collectors; // Utilidad para recoger elementos de un stream en una lista

@Repository // Spring crea una instancia única y la inyecta donde se necesite el repositorio
public class DoctorRepository { // Implementación en memoria (no usa base de datos en este ejemplo)

    private final List<Doctor> doctores = new ArrayList<>(); // Lista mutable pero la referencia del campo es final

    @PostConstruct // Se ejecuta una vez después del constructor y de inyectar dependencias
    public void init() { // Carga datos de ejemplo (10 doctores) al arrancar la aplicación
        doctores.add(new Doctor(1L, "Carlos", "González", "Cardiología", // Doctor 1: cardiólogo disponible
                "+56 9 1234 5678", "carlos.gonzalez@clinica.cl", "Consultorio 101", true));
        doctores.add(new Doctor(2L, "María", "Rodríguez", "Dermatología", // Doctor 2: dermatóloga disponible
                "+56 9 2345 6789", "maria.rodriguez@clinica.cl", "Consultorio 102", true));
        doctores.add(new Doctor(3L, "Andrés", "Muñoz", "Pediatría", // Doctor 3: pediatra disponible
                "+56 9 3456 7890", "andres.munoz@clinica.cl", "Consultorio 201", true));
        doctores.add(new Doctor(4L, "Valentina", "Soto", "Neurología", // Doctor 4: neuróloga no disponible
                "+56 9 4567 8901", "valentina.soto@clinica.cl", "Consultorio 202", false));
        doctores.add(new Doctor(5L, "Felipe", "Araya", "Traumatología", // Doctor 5: traumatólogo disponible
                "+56 9 5678 9012", "felipe.araya@clinica.cl", "Consultorio 301", true));
        doctores.add(new Doctor(6L, "Constanza", "Díaz", "Ginecología", // Doctor 6: ginecóloga disponible
                "+56 9 6789 0123", "constanza.diaz@clinica.cl", "Consultorio 302", true));
        doctores.add(new Doctor(7L, "Rodrigo", "Pérez", "Oftalmología", // Doctor 7: oftalmólogo no disponible
                "+56 9 7890 1234", "rodrigo.perez@clinica.cl", "Consultorio 401", false));
        doctores.add(new Doctor(8L, "Catalina", "Fernández", "Medicina General", // Doctor 8: medicina general disponible
                "+56 9 8901 2345", "catalina.fernandez@clinica.cl", "Consultorio 402", true));
        doctores.add(new Doctor(9L, "Sebastián", "Vargas", "Cardiología", // Doctor 9: cardiólogo disponible
                "+56 9 9012 3456", "sebastian.vargas@clinica.cl", "Consultorio 103", true));
        doctores.add(new Doctor(10L, "Francisca", "López", "Pediatría", // Doctor 10: pediatra disponible
                "+56 9 0123 4567", "francisca.lopez@clinica.cl", "Consultorio 203", true));
    }

    public List<Doctor> findAll() { // Devuelve todos los doctores almacenados
        return List.copyOf(doctores); // Lista inmutable: no se puede modificar la colección desde fuera
    }

    public Optional<Doctor> findById(Long id) { // Busca un doctor por su identificador
        return doctores.stream() // Convierte la lista en un flujo para operaciones funcionales
                .filter(d -> d.getId().equals(id)) // Conserva solo el elemento cuyo id coincide con el parámetro
                .findFirst(); // Obtiene el primero que cumple el filtro, o Optional vacío si no hay ninguno
    }

    public List<Doctor> findByEspecialidad(String especialidad) { // Busca doctores por especialidad médica
        return doctores.stream() // Convierte la lista en un flujo funcional
                .filter(d -> d.getEspecialidad().equalsIgnoreCase(especialidad)) // Filtra ignorando mayúsculas/minúsculas
                .collect(Collectors.toList()); // Recolecta los resultados filtrados en una nueva lista
    }
}
