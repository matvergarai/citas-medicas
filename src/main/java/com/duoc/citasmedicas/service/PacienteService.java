package com.duoc.citasmedicas.service;

import com.duoc.citasmedicas.entity.Paciente;
import com.duoc.citasmedicas.exception.RecursoNoEncontradoException;
import com.duoc.citasmedicas.exception.ReglaNegocioException;
import com.duoc.citasmedicas.repository.PacienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PacienteService {

    private static final Logger log = LoggerFactory.getLogger(PacienteService.class);

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {                       // Inyección por constructor
        this.pacienteRepository = pacienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Paciente> obtenerTodos() {
        log.info("Obteniendo listado completo de pacientes");
        return pacienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente obtenerPorId(Long id) {
        log.debug("Buscando paciente con id={}", id);
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con ID " + id + " no existe"));
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorRut(String rut) {
        log.debug("Buscando paciente con rut={}", rut);
        return pacienteRepository.findByRut(rut)
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con RUT " + rut + " no existe"));
    }

    @Transactional
    public Paciente crear(Paciente paciente) {
        if (pacienteRepository.existsByRut(paciente.getRut())) {                          // Unicidad del RUT
            throw new ReglaNegocioException("Ya existe un paciente registrado con el RUT " + paciente.getRut());
        }
        paciente.setId(null);                                                             // El id lo asigna la secuencia Oracle
        Paciente guardado = pacienteRepository.save(paciente);
        log.info("Paciente creado con id={}, rut={}", guardado.getId(), guardado.getRut());
        return guardado;
    }

    @Transactional
    public Paciente actualizar(Long id, Paciente datosActualizados) {
        Paciente existente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El paciente con ID " + id + " no existe"));
        if (!existente.getRut().equals(datosActualizados.getRut())                        // Cambia el RUT y el nuevo ya está en uso
                && pacienteRepository.existsByRut(datosActualizados.getRut())) {
            throw new ReglaNegocioException("Ya existe otro paciente con el RUT " + datosActualizados.getRut());
        }
        existente.setNombre(datosActualizados.getNombre());
        existente.setApellido(datosActualizados.getApellido());
        existente.setRut(datosActualizados.getRut());
        existente.setTelefono(datosActualizados.getTelefono());
        existente.setEmail(datosActualizados.getEmail());
        existente.setFechaNacimiento(datosActualizados.getFechaNacimiento());
        existente.setDireccion(datosActualizados.getDireccion());
        Paciente actualizado = pacienteRepository.save(existente);
        log.info("Paciente actualizado id={}", actualizado.getId());
        return actualizado;
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pacienteRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("El paciente con ID " + id + " no existe");
        }
        pacienteRepository.deleteById(id);
        log.warn("Paciente eliminado id={}", id);                                         // WARN para destacar bajas en los logs
    }
}
