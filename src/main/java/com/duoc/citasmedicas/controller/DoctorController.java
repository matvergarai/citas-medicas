package com.duoc.citasmedicas.controller;

import com.duoc.citasmedicas.entity.Doctor;
import com.duoc.citasmedicas.service.DoctorService;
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
@RequestMapping("/api/doctores")
public class DoctorController {

    private static final Logger log = LoggerFactory.getLogger(DoctorController.class);

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // Envuelve la entidad en un EntityModel y le asocia los enlaces HATEOAS del recurso.
    private EntityModel<Doctor> toModel(Doctor doctor) {
        return EntityModel.of(doctor,
                linkTo(methodOn(DoctorController.class).obtenerPorId(doctor.getId())).withSelfRel(),                                  // self
                linkTo(methodOn(DoctorController.class).obtenerTodos()).withRel("doctores"),                                          // colección
                linkTo(methodOn(DoctorController.class).obtenerPorEspecialidad(doctor.getEspecialidad())).withRel("especialidad"),    // doctores de la misma especialidad
                linkTo(methodOn(DoctorController.class).actualizar(doctor.getId(), doctor)).withRel("actualizar"),                    // PUT
                linkTo(methodOn(DoctorController.class).eliminar(doctor.getId())).withRel("eliminar"),                                // DELETE
                linkTo(methodOn(CitaMedicaController.class).obtenerPorDoctorId(doctor.getId())).withRel("citas"));                    // recurso relacionado
    }

    @GetMapping // Listado completo de doctores envuelto en CollectionModel.
    public CollectionModel<EntityModel<Doctor>> obtenerTodos() {
        log.debug("GET /api/doctores");
        List<EntityModel<Doctor>> doctores = doctorService.obtenerTodos().stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(doctores,
                linkTo(methodOn(DoctorController.class).obtenerTodos()).withSelfRel());
    }

    @GetMapping("/{id}") // Detalle por id; 404 si no existe.
    public EntityModel<Doctor> obtenerPorId(@PathVariable Long id) {
        log.debug("GET /api/doctores/{}", id);
        return toModel(doctorService.obtenerPorId(id));
    }

    @GetMapping("/especialidad/{especialidad}") // Filtra doctores por especialidad.
    public CollectionModel<EntityModel<Doctor>> obtenerPorEspecialidad(@PathVariable String especialidad) {
        log.debug("GET /api/doctores/especialidad/{}", especialidad);
        List<EntityModel<Doctor>> doctores = doctorService.obtenerPorEspecialidad(especialidad).stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(doctores,
                linkTo(methodOn(DoctorController.class).obtenerPorEspecialidad(especialidad)).withSelfRel(),
                linkTo(methodOn(DoctorController.class).obtenerTodos()).withRel("doctores"));
    }

    @PostMapping // Alta del doctor; @Valid dispara las validaciones de la entidad.
    public ResponseEntity<EntityModel<Doctor>> crear(@Valid @RequestBody Doctor doctor) {
        log.info("POST /api/doctores - creando doctor '{}' {}", doctor.getNombre(), doctor.getApellido());
        Doctor creado = doctorService.crear(doctor);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(creado));
    }

    @PutMapping("/{id}") // Actualización completa del doctor.
    public EntityModel<Doctor> actualizar(@PathVariable Long id, @Valid @RequestBody Doctor doctor) {
        log.info("PUT /api/doctores/{}", id);
        return toModel(doctorService.actualizar(id, doctor));
    }

    @DeleteMapping("/{id}") // Baja del doctor; responde 204.
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.warn("DELETE /api/doctores/{}", id);
        doctorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
