package com.duoc.citasmedicas.service; // Capa de lógica de negocio (orquesta repositorios; aquí irían reglas más allá del CRUD simple)

import com.duoc.citasmedicas.entity.Doctor; // Modelo de dominio que expone al controlador
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException; // Excepción propia para errores 404
import com.duoc.citasmedicas.repository.DoctorRepository; // Abstracción del origen de datos (ahora JpaRepository sobre Oracle)
import org.slf4j.Logger; // Interfaz estándar de logging en el ecosistema Spring
import org.slf4j.LoggerFactory; // Fábrica para obtener un Logger vinculado a esta clase
import org.springframework.stereotype.Service; // Registra el bean como componente @Service en el contenedor Spring
import org.springframework.transaction.annotation.Transactional; // Permite envolver métodos en una transacción (rollback automático ante excepciones)

import java.util.List; // Colección devuelta al listar todos los doctores

@Service // Spring inyecta esta clase donde se declare DoctorService en el constructor
public class DoctorService { // Fachada de negocio usada por DoctorController

    private static final Logger log = LoggerFactory.getLogger(DoctorService.class); // Logger estático para registrar eventos y errores de este servicio

    private final DoctorRepository doctorRepository; // Dependencia al repositorio (inmutable)

    public DoctorService(DoctorRepository doctorRepository) { // Inyección por constructor (recomendada en Spring)
        this.doctorRepository = doctorRepository; // Asigna el repositorio inyectado
    }

    @Transactional(readOnly = true) // Operación de solo lectura: optimiza y no inicia commit innecesario
    public List<Doctor> obtenerTodos() { // Caso de uso: listar todos los doctores del sistema
        log.info("Obteniendo listado completo de doctores"); // Log INFO: operación de consulta
        return doctorRepository.findAll(); // Delegación al repositorio (Hibernate genera SELECT * FROM DOCTOR)
    }

    @Transactional(readOnly = true) // Operación de solo lectura sobre la BD
    public Doctor obtenerPorId(Long id) { // Caso de uso: obtener detalle de un doctor por identificador
        log.debug("Buscando doctor con id={}", id); // Log DEBUG: detalle útil solo en diagnóstico
        return doctorRepository.findById(id) // Intenta localizar el doctor por su PK
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + id + " no existe")); // Si no existe, lanza 404
    }

    @Transactional(readOnly = true) // Operación de solo lectura sobre la BD
    public List<Doctor> obtenerPorEspecialidad(String especialidad) { // Caso de uso: filtrar doctores por especialidad médica
        log.info("Buscando doctores por especialidad '{}'", especialidad); // Log INFO con el filtro aplicado
        return doctorRepository.buscarPorEspecialidadParcial(especialidad); // Usa la consulta JPQL con LIKE %especialidad%
    }

    @Transactional // Operación transaccional de escritura (commit si todo OK, rollback ante excepciones)
    public Doctor crear(Doctor doctor) { // Caso de uso: registrar un nuevo doctor en el sistema
        doctor.setId(null); // Asegura que el ID se genere por la secuencia Oracle (no se reutilice uno enviado por el cliente)
        Doctor guardado = doctorRepository.save(doctor); // Persiste el doctor; Hibernate retorna la entidad con el ID asignado
        log.info("Doctor creado con id={}, nombre={} {}", guardado.getId(), guardado.getNombre(), guardado.getApellido()); // Log INFO con datos del doctor creado
        return guardado; // Retorna la entidad persistida con su ID
    }

    @Transactional // Operación transaccional de escritura (actualización completa)
    public Doctor actualizar(Long id, Doctor datosActualizados) { // Caso de uso: modificar todos los datos de un doctor existente
        Doctor existente = doctorRepository.findById(id) // Busca el doctor actual en la BD
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + id + " no existe")); // Si no existe, lanza 404
        existente.setNombre(datosActualizados.getNombre()); // Actualiza el nombre con el valor recibido
        existente.setApellido(datosActualizados.getApellido()); // Actualiza el apellido
        existente.setEspecialidad(datosActualizados.getEspecialidad()); // Actualiza la especialidad
        existente.setTelefono(datosActualizados.getTelefono()); // Actualiza el teléfono
        existente.setEmail(datosActualizados.getEmail()); // Actualiza el email
        existente.setConsultorio(datosActualizados.getConsultorio()); // Actualiza el consultorio
        existente.setDisponible(datosActualizados.isDisponible()); // Actualiza el estado de disponibilidad
        Doctor actualizado = doctorRepository.save(existente); // Hibernate genera un UPDATE sobre la fila existente
        log.info("Doctor actualizado id={}", actualizado.getId()); // Log INFO del resultado de la operación
        return actualizado; // Retorna la entidad ya actualizada
    }

    @Transactional // Operación transaccional de escritura (eliminación)
    public void eliminar(Long id) { // Caso de uso: dar de baja un doctor del sistema
        if (!doctorRepository.existsById(id)) { // Verifica que exista antes de intentar eliminar
            throw new RecursoNoEncontradoException("El doctor con ID " + id + " no existe"); // Si no existe, lanza 404
        }
        doctorRepository.deleteById(id); // Hibernate genera el DELETE sobre la tabla DOCTOR
        log.warn("Doctor eliminado id={}", id); // Log WARN: las eliminaciones merecen una marca más visible en los logs
    }
}
