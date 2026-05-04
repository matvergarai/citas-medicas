package com.duoc.citasmedicas.repository;

import com.duoc.citasmedicas.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findByEspecialidadIgnoreCase(String especialidad);                        // Coincidencia exacta, case-insensitive

    /** Coincidencia parcial sobre especialidad (contains, case-insensitive). */
    @Query("SELECT d FROM Doctor d WHERE UPPER(d.especialidad) LIKE UPPER(CONCAT('%', :especialidad, '%'))")
    List<Doctor> buscarPorEspecialidadParcial(@Param("especialidad") String especialidad);
}
