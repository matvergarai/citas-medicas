package com.duoc.citasmedicas.service;

import com.duoc.citasmedicas.entity.Doctor;
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException;
import com.duoc.citasmedicas.repository.DoctorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DoctorService {

    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {                             // Inyección por constructor
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public List<Doctor> obtenerTodos() {
        log.info("Obteniendo listado completo de doctores");
        return doctorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Doctor obtenerPorId(Long id) {
        log.debug("Buscando doctor con id={}", id);
        return doctorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public List<Doctor> obtenerPorEspecialidad(String especialidad) {
        log.info("Buscando doctores por especialidad '{}'", especialidad);
        return doctorRepository.buscarPorEspecialidadParcial(especialidad);              // JPQL con LIKE %especialidad%
    }

    @Transactional
    public Doctor crear(Doctor doctor) {
        doctor.setId(null);                                                              // El id lo asigna la secuencia Oracle
        Doctor guardado = doctorRepository.save(doctor);
        log.info("Doctor creado con id={}, nombre={} {}", guardado.getId(), guardado.getNombre(), guardado.getApellido());
        return guardado;
    }

    @Transactional
    public Doctor actualizar(Long id, Doctor datosActualizados) {
        Doctor existente = doctorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El doctor con ID " + id + " no existe"));
        existente.setNombre(datosActualizados.getNombre());
        existente.setApellido(datosActualizados.getApellido());
        existente.setEspecialidad(datosActualizados.getEspecialidad());
        existente.setTelefono(datosActualizados.getTelefono());
        existente.setEmail(datosActualizados.getEmail());
        existente.setConsultorio(datosActualizados.getConsultorio());
        existente.setDisponible(datosActualizados.isDisponible());
        Doctor actualizado = doctorRepository.save(existente);
        log.info("Doctor actualizado id={}", actualizado.getId());
        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("El doctor con ID " + id + " no existe");
        }
        doctorRepository.deleteById(id);
        log.warn("Doctor eliminado id={}", id);                                          // WARN para destacar bajas en los logs
    }
}
