package com.duoc.citasmedicas.repository; // Paquete de la capa de acceso a datos (repositorio de pacientes)

import com.duoc.citasmedicas.entity.Paciente; // Entidad JPA que se persiste/consulta
import org.springframework.data.jpa.repository.JpaRepository; // Interfaz base de Spring Data JPA con CRUD y paginación
import org.springframework.stereotype.Repository; // Registra la clase como componente de persistencia en el contexto Spring

import java.util.Optional; // Contenedor que puede tener o no un Paciente (evita null en findByRut)

@Repository // Spring crea una instancia única del repositorio y la inyecta donde se necesite
public interface PacienteRepository extends JpaRepository<Paciente, Long> { // JpaRepository provee findAll, findById, save, delete, etc.

    // Derivación de consulta: Spring genera el SQL automáticamente a partir del nombre del método
    Optional<Paciente> findByRut(String rut); // Busca un paciente por su RUT chileno único (ej: "12.345.678-9")

    // Derivación de consulta: verifica existencia sin traer la entidad completa (más eficiente)
    boolean existsByRut(String rut); // Retorna true si ya existe un paciente con ese RUT (útil para validar duplicados)
}
