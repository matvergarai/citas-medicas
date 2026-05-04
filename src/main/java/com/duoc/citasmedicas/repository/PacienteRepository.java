package com.duoc.citasmedicas.repository;

import com.duoc.citasmedicas.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByRut(String rut);                      // Búsqueda por RUT (clave única de negocio)

    boolean existsByRut(String rut);                               // Verificación de duplicados sin traer la entidad
}
