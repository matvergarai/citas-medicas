package com.duoc.citasmedicas.service; // Capa de lógica de negocio (orquesta repositorios; aquí irían reglas más allá del CRUD simple)

import com.duoc.citasmedicas.entity.Doctor; // Modelo de dominio que expone al controlador
import com.duoc.citasmedicas.repository.DoctorRepository; // Abstracción del origen de datos (en memoria en este proyecto)
import org.springframework.stereotype.Service; // Registra el bean como componente @Service en el contenedor Spring

import java.util.List; // Colección devuelta al listar todos los doctores
import java.util.Optional; // Encapsula el resultado de búsqueda por id sin usar null

@Service // Spring inyecta esta clase donde se declare DoctorService en el constructor
public class DoctorService { // Fachada de negocio usada por DoctorController

    private final DoctorRepository doctorRepository; // Dependencia al repositorio (inmutable)

    public DoctorService(DoctorRepository doctorRepository) { // Inyección por constructor (recomendada en Spring)
        this.doctorRepository = doctorRepository; // Asigna el repositorio inyectado
    }

    public List<Doctor> obtenerTodos() { // Caso de uso: listar todos los doctores del sistema
        return doctorRepository.findAll(); // Delegación al repositorio
    }

    public Optional<Doctor> obtenerPorId(Long id) { // Caso de uso: obtener detalle de un doctor por identificador
        return doctorRepository.findById(id); // Delegación; vacío si el id no existe
    }

    public List<Doctor> obtenerPorEspecialidad(String especialidad) { // Caso de uso: filtrar doctores por especialidad médica
        return doctorRepository.findByEspecialidad(especialidad); // Delegación; lista vacía si no hay coincidencias
    }
}
