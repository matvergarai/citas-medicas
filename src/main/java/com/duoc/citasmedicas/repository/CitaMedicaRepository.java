package com.duoc.citasmedicas.repository;

import com.duoc.citasmedicas.entity.CitaMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitaMedicaRepository extends JpaRepository<CitaMedica, Long> {

    List<CitaMedica> findByDoctorId(Long doctorId);

    List<CitaMedica> findByPacienteId(Long pacienteId);

    List<CitaMedica> findByEstadoIgnoreCase(String estado);

    List<CitaMedica> findByDoctorIdAndFechaAndEstado(Long doctorId, String fecha, String estado);   // Disponibilidad por día

    boolean existsByDoctorIdAndFechaAndHoraAndEstado(Long doctorId, String fecha, String hora,      // Detección de choques de agenda
                                                     String estado);
}
