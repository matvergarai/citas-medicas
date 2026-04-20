package com.duoc.citasmedicas.repository; // Paquete de la capa de acceso a datos (repositorio de citas médicas)

import com.duoc.citasmedicas.entity.CitaMedica; // Entidad JPA que se persiste/consulta
import org.springframework.data.jpa.repository.JpaRepository; // Interfaz base de Spring Data JPA con CRUD y paginación
import org.springframework.stereotype.Repository; // Registra la clase como componente de persistencia en el contexto Spring

import java.util.List; // Colección devuelta por los métodos de búsqueda

@Repository // Spring crea una instancia única del repositorio y la inyecta donde se necesite
public interface CitaMedicaRepository extends JpaRepository<CitaMedica, Long> { // JpaRepository provee findAll, findById, save, delete, etc.

    // Derivación de consulta: busca citas asociadas a un doctor específico
    List<CitaMedica> findByDoctorId(Long doctorId); // Retorna todas las citas del doctor indicado

    // Derivación de consulta: busca citas asociadas a un paciente específico
    List<CitaMedica> findByPacienteId(Long pacienteId); // Retorna todas las citas del paciente indicado

    // Derivación de consulta: filtra por estado sin distinguir mayúsculas/minúsculas
    List<CitaMedica> findByEstadoIgnoreCase(String estado); // Retorna todas las citas con el estado indicado (PROGRAMADA, COMPLETADA, CANCELADA)

    // Derivación de consulta: citas programadas de un doctor en una fecha específica (para calcular disponibilidad)
    List<CitaMedica> findByDoctorIdAndFechaAndEstado(Long doctorId, String fecha, String estado); // Retorna las citas de ese doctor en esa fecha con el estado dado

    // Derivación de consulta: verifica si ya existe una cita en un horario exacto (para detectar choques de agenda)
    boolean existsByDoctorIdAndFechaAndHoraAndEstado(Long doctorId, String fecha, String hora, String estado); // True si el doctor ya tiene una cita en ese día/hora con el estado indicado
}
