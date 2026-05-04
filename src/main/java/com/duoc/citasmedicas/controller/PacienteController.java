package com.duoc.citasmedicas.controller;

import com.duoc.citasmedicas.entity.Paciente;
import com.duoc.citasmedicas.service.PacienteService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private static final Logger log = LoggerFactory.getLogger(PacienteController.class);

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    // Envuelve la entidad en un EntityModel y le asocia los enlaces HATEOAS del recurso.
    private EntityModel<Paciente> toModel(Paciente paciente) {
        return EntityModel.of(paciente,
                linkTo(methodOn(PacienteController.class).obtenerPorId(paciente.getId())).withSelfRel(),                  // self
                linkTo(methodOn(PacienteController.class).obtenerTodos()).withRel("pacientes"),                            // colección
                linkTo(methodOn(PacienteController.class).actualizar(paciente.getId(), paciente)).withRel("actualizar"),   // PUT
                linkTo(methodOn(PacienteController.class).eliminar(paciente.getId())).withRel("eliminar"),                 // DELETE
                linkTo(methodOn(CitaMedicaController.class).obtenerPorPacienteId(paciente.getId())).withRel("citas"));     // recurso relacionado
    }

    @GetMapping // Listado completo envuelto en CollectionModel para incluir self.
    public CollectionModel<EntityModel<Paciente>> obtenerTodos() {
        log.debug("GET /api/pacientes");
        List<EntityModel<Paciente>> pacientes = pacienteService.obtenerTodos().stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(pacientes,
                linkTo(methodOn(PacienteController.class).obtenerTodos()).withSelfRel());
    }

    @GetMapping("/{id}") // Detalle por id; el servicio lanza 404 si no existe.
    public EntityModel<Paciente> obtenerPorId(@PathVariable Long id) {
        log.debug("GET /api/pacientes/{}", id);
        return toModel(pacienteService.obtenerPorId(id));
    }

    @GetMapping("/rut/{rut}") // Búsqueda por RUT (campo único de negocio).
    public EntityModel<Paciente> buscarPorRut(@PathVariable String rut) {
        log.debug("GET /api/pacientes/rut/{}", rut);
        return toModel(pacienteService.buscarPorRut(rut));
    }

    @PostMapping // Alta del paciente; @Valid dispara las validaciones de la entidad.
    public ResponseEntity<EntityModel<Paciente>> crear(@Valid @RequestBody Paciente paciente) {
        log.info("POST /api/pacientes - creando paciente rut={}", paciente.getRut());
        Paciente creado = pacienteService.crear(paciente);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(creado));
    }

    @PutMapping("/{id}") // Actualización completa del paciente.
    public EntityModel<Paciente> actualizar(@PathVariable Long id, @Valid @RequestBody Paciente paciente) {
        log.info("PUT /api/pacientes/{}", id);
        return toModel(pacienteService.actualizar(id, paciente));
    }

    @DeleteMapping("/{id}") // Baja del paciente; responde 204 sin cuerpo.
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.warn("DELETE /api/pacientes/{}", id);
        pacienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
