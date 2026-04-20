package com.duoc.citasmedicas.repository; // Paquete de la capa de acceso a datos (repositorio de doctores)

import com.duoc.citasmedicas.entity.Doctor; // Entidad JPA que se persiste/consulta
import org.springframework.data.jpa.repository.JpaRepository; // Interfaz base de Spring Data JPA con CRUD y paginación
import org.springframework.data.jpa.repository.Query; // Permite definir consultas JPQL/SQL personalizadas
import org.springframework.data.repository.query.Param; // Vincula parámetros nombrados con los de la consulta
import org.springframework.stereotype.Repository; // Registra la clase como componente de persistencia en el contexto Spring

import java.util.List; // Colección devuelta por findByEspecialidad

@Repository // Spring crea una instancia única del repositorio y la inyecta donde se necesite
public interface DoctorRepository extends JpaRepository<Doctor, Long> { // JpaRepository provee findAll, findById, save, delete, etc.

    // Derivación de consulta: Spring genera el SQL a partir del nombre del método (búsqueda exacta, case-sensitive)
    List<Doctor> findByEspecialidadIgnoreCase(String especialidad); // Busca doctores cuya especialidad coincide sin distinguir mayúsculas/minúsculas

    // Consulta JPQL personalizada: búsqueda por coincidencia parcial y sin acentos (usa la función SQL TRANSLATE de Oracle)
    @Query("SELECT d FROM Doctor d WHERE UPPER(d.especialidad) LIKE UPPER(CONCAT('%', :especialidad, '%'))") // JPQL: filtra por coincidencia parcial en especialidad
    List<Doctor> buscarPorEspecialidadParcial(@Param("especialidad") String especialidad); // Devuelve todos los doctores cuya especialidad contenga el texto (case-insensitive)
}
