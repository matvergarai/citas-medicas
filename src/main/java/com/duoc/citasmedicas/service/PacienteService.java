package com.duoc.citasmedicas.service; // Capa de lógica de negocio (orquesta repositorios; aquí irían reglas más allá del CRUD simple)

import com.duoc.citasmedicas.entity.Paciente; // Modelo de dominio que expone al controlador
import com.duoc.citasmedicas.repository.PacienteRepository; // Abstracción del origen de datos (en memoria en este proyecto)
import org.springframework.stereotype.Service; // Registra el bean como componente @Service en el contenedor Spring

import java.util.List; // Colección devuelta al listar todos los pacientes
import java.util.Optional; // Encapsula el resultado de búsqueda por id o RUT sin usar null

@Service // Spring inyecta esta clase donde se declare PacienteService en el constructor
public class PacienteService { // Fachada de negocio usada por PacienteController

    private final PacienteRepository pacienteRepository; // Dependencia al repositorio (inmutable)

    public PacienteService(PacienteRepository pacienteRepository) { // Inyección por constructor (recomendada en Spring)
        this.pacienteRepository = pacienteRepository; // Asigna el repositorio inyectado
    }

    public List<Paciente> obtenerTodos() { // Caso de uso: listar todos los pacientes del sistema
        return pacienteRepository.findAll(); // Delegación al repositorio
    }

    public Optional<Paciente> obtenerPorId(Long id) { // Caso de uso: obtener detalle de un paciente por identificador
        return pacienteRepository.findById(id); // Delegación; vacío si el id no existe
    }

    public Optional<Paciente> buscarPorRut(String rut) { // Caso de uso: buscar paciente por su RUT chileno
        return pacienteRepository.findByRut(rut); // Delegación; vacío si el RUT no existe en el sistema
    }
}
