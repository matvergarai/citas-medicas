package com.duoc.citasmedicas.service; // Capa de lógica de negocio (orquesta repositorios; aquí irían reglas más allá del CRUD simple)

import com.duoc.citasmedicas.entity.Paciente; // Modelo de dominio que expone al controlador
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException; // Excepción propia para errores 404
import com.duoc.citasmedicas.exception.ReglaNegocioException; // Excepción propia para errores 400 (regla de negocio)
import com.duoc.citasmedicas.repository.PacienteRepository; // Abstracción del origen de datos (ahora JpaRepository sobre Oracle)
import org.slf4j.Logger; // Interfaz estándar de logging en el ecosistema Spring
import org.slf4j.LoggerFactory; // Fábrica para obtener un Logger vinculado a esta clase
import org.springframework.stereotype.Service; // Registra el bean como componente @Service en el contenedor Spring
import org.springframework.transaction.annotation.Transactional; // Permite envolver métodos en una transacción (rollback automático ante excepciones)

import java.util.List; // Colección devuelta al listar todos los pacientes

@Service // Spring inyecta esta clase donde se declare PacienteService en el constructor
public class PacienteService { // Fachada de negocio usada por PacienteController

    private static final Logger log = LoggerFactory.getLogger(PacienteService.class); // Logger estático para registrar eventos y errores de este servicio

    private final PacienteRepository pacienteRepository; // Dependencia al repositorio (inmutable)

    public PacienteService(PacienteRepository pacienteRepository) { // Inyección por constructor (recomendada en Spring)
        this.pacienteRepository = pacienteRepository; // Asigna el repositorio inyectado
    }

    @Transactional(readOnly = true) // Operación de solo lectura: optimiza y no inicia commit innecesario
    public List<Paciente> obtenerTodos() { // Caso de uso: listar todos los pacientes del sistema
        log.info("Obteniendo listado completo de pacientes"); // Log INFO: operación de consulta
        return pacienteRepository.findAll(); // Delegación al repositorio (Hibernate genera SELECT * FROM PACIENTE)
    }

    @Transactional(readOnly = true) // Operación de solo lectura sobre la BD
    public Paciente obtenerPorId(Long id) { // Caso de uso: obtener detalle de un paciente por identificador
        log.debug("Buscando paciente con id={}", id); // Log DEBUG: detalle útil solo en diagnóstico
        return pacienteRepository.findById(id) // Intenta localizar el paciente por su PK
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con ID " + id + " no existe")); // Si no existe, lanza 404
    }

    @Transactional(readOnly = true) // Operación de solo lectura sobre la BD
    public Paciente buscarPorRut(String rut) { // Caso de uso: buscar paciente por su RUT chileno
        log.debug("Buscando paciente con rut={}", rut); // Log DEBUG con el RUT buscado
        return pacienteRepository.findByRut(rut) // Consulta derivada por campo único RUT
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con RUT " + rut + " no existe")); // Si no existe, lanza 404
    }

    @Transactional // Operación transaccional de escritura (commit si todo OK, rollback ante excepciones)
    public Paciente crear(Paciente paciente) { // Caso de uso: registrar un nuevo paciente en el sistema
        if (pacienteRepository.existsByRut(paciente.getRut())) { // Verifica unicidad del RUT antes de insertar
            throw new ReglaNegocioException("Ya existe un paciente registrado con el RUT " + paciente.getRut()); // Regla de negocio: no duplicar RUT
        }
        paciente.setId(null); // Asegura que el ID se genere por la secuencia Oracle
        Paciente guardado = pacienteRepository.save(paciente); // Persiste el paciente; Hibernate retorna la entidad con el ID asignado
        log.info("Paciente creado con id={}, rut={}", guardado.getId(), guardado.getRut()); // Log INFO con datos del paciente creado
        return guardado; // Retorna la entidad persistida con su ID
    }

    @Transactional // Operación transaccional de escritura (actualización completa)
    public Paciente actualizar(Long id, Paciente datosActualizados) { // Caso de uso: modificar los datos de un paciente existente
        Paciente existente = pacienteRepository.findById(id) // Busca el paciente actual en la BD
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con ID " + id + " no existe")); // Si no existe, lanza 404
        if (!existente.getRut().equals(datosActualizados.getRut()) // Si cambió el RUT
                && pacienteRepository.existsByRut(datosActualizados.getRut())) { // Y el nuevo RUT ya está usado por otro paciente
            throw new ReglaNegocioException("Ya existe otro paciente con el RUT " + datosActualizados.getRut()); // Regla de negocio: no duplicar RUT
        }
        existente.setNombre(datosActualizados.getNombre()); // Actualiza el nombre con el valor recibido
        existente.setApellido(datosActualizados.getApellido()); // Actualiza el apellido
        existente.setRut(datosActualizados.getRut()); // Actualiza el RUT
        existente.setTelefono(datosActualizados.getTelefono()); // Actualiza el teléfono
        existente.setEmail(datosActualizados.getEmail()); // Actualiza el email
        existente.setFechaNacimiento(datosActualizados.getFechaNacimiento()); // Actualiza la fecha de nacimiento
        existente.setDireccion(datosActualizados.getDireccion()); // Actualiza la dirección
        Paciente actualizado = pacienteRepository.save(existente); // Hibernate genera un UPDATE sobre la fila existente
        log.info("Paciente actualizado id={}", actualizado.getId()); // Log INFO del resultado de la operación
        return actualizado; // Retorna la entidad ya actualizada
    }

    @Transactional // Operación transaccional de escritura (eliminación)
    public void eliminar(Long id) { // Caso de uso: dar de baja un paciente del sistema
        if (!pacienteRepository.existsById(id)) { // Verifica que exista antes de intentar eliminar
            throw new RecursoNoEncontradoException("El paciente con ID " + id + " no existe"); // Si no existe, lanza 404
        }
        pacienteRepository.deleteById(id); // Hibernate genera el DELETE sobre la tabla PACIENTE
        log.warn("Paciente eliminado id={}", id); // Log WARN: las eliminaciones merecen una marca más visible en los logs
    }
}
