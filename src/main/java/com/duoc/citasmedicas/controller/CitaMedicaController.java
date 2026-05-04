package com.duoc.citasmedicas.controller;

import com.duoc.citasmedicas.entity.CitaMedica;
import com.duoc.citasmedicas.service.CitaMedicaService;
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
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
public class CitaMedicaController {

    private static final Logger log = LoggerFactory.getLogger(CitaMedicaController.class);

    private final CitaMedicaService citaMedicaService;

    public CitaMedicaController(CitaMedicaService citaMedicaService) {
        this.citaMedicaService = citaMedicaService;
    }

    // Envuelve la entidad en un EntityModel y le asocia los enlaces HATEOAS del recurso.
    private EntityModel<CitaMedica> toModel(CitaMedica cita) {
        return EntityModel.of(cita,
                linkTo(methodOn(CitaMedicaController.class).obtenerPorId(cita.getId())).withSelfRel(),                          // self
                linkTo(methodOn(CitaMedicaController.class).obtenerTodas()).withRel("citas"),                                   // colección
                linkTo(methodOn(DoctorController.class).obtenerPorId(cita.getDoctorId())).withRel("doctor"),                    // recurso relacionado
                linkTo(methodOn(PacienteController.class).obtenerPorId(cita.getPacienteId())).withRel("paciente"),              // recurso relacionado
                linkTo(methodOn(CitaMedicaController.class).cancelarCita(cita.getId())).withRel("cancelar"),                    // PUT cambio de estado
                linkTo(methodOn(CitaMedicaController.class).actualizar(cita.getId(), cita)).withRel("actualizar"),              // PUT
                linkTo(methodOn(CitaMedicaController.class).eliminar(cita.getId())).withRel("eliminar"));                       // DELETE
    }

    @GetMapping // Listado completo de citas envuelto en CollectionModel.
    public CollectionModel<EntityModel<CitaMedica>> obtenerTodas() {
        log.debug("GET /api/citas");
        List<EntityModel<CitaMedica>> citas = citaMedicaService.obtenerTodas().stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(citas,
                linkTo(methodOn(CitaMedicaController.class).obtenerTodas()).withSelfRel());
    }

    @GetMapping("/{id}") // Detalle de la cita por id; 404 si no existe.
    public EntityModel<CitaMedica> obtenerPorId(@PathVariable Long id) {
        log.debug("GET /api/citas/{}", id);
        return toModel(citaMedicaService.obtenerPorId(id));
    }

    @GetMapping("/doctor/{doctorId}") // Citas asignadas a un doctor específico.
    public CollectionModel<EntityModel<CitaMedica>> obtenerPorDoctorId(@PathVariable Long doctorId) {
        log.debug("GET /api/citas/doctor/{}", doctorId);
        List<EntityModel<CitaMedica>> citas = citaMedicaService.obtenerPorDoctorId(doctorId).stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(citas,
                linkTo(methodOn(CitaMedicaController.class).obtenerPorDoctorId(doctorId)).withSelfRel(),
                linkTo(methodOn(DoctorController.class).obtenerPorId(doctorId)).withRel("doctor"),
                linkTo(methodOn(CitaMedicaController.class).obtenerTodas()).withRel("citas"));
    }

    @GetMapping("/paciente/{pacienteId}") // Citas asociadas a un paciente específico.
    public CollectionModel<EntityModel<CitaMedica>> obtenerPorPacienteId(@PathVariable Long pacienteId) {
        log.debug("GET /api/citas/paciente/{}", pacienteId);
        List<EntityModel<CitaMedica>> citas = citaMedicaService.obtenerPorPacienteId(pacienteId).stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(citas,
                linkTo(methodOn(CitaMedicaController.class).obtenerPorPacienteId(pacienteId)).withSelfRel(),
                linkTo(methodOn(PacienteController.class).obtenerPorId(pacienteId)).withRel("paciente"),
                linkTo(methodOn(CitaMedicaController.class).obtenerTodas()).withRel("citas"));
    }

    @GetMapping("/estado/{estado}") // Filtra citas por estado (PROGRAMADA, CANCELADA, etc.).
    public CollectionModel<EntityModel<CitaMedica>> obtenerPorEstado(@PathVariable String estado) {
        log.debug("GET /api/citas/estado/{}", estado);
        List<EntityModel<CitaMedica>> citas = citaMedicaService.obtenerPorEstado(estado).stream()
                .map(this::toModel)
                .toList();
        return CollectionModel.of(citas,
                linkTo(methodOn(CitaMedicaController.class).obtenerPorEstado(estado)).withSelfRel(),
                linkTo(methodOn(CitaMedicaController.class).obtenerTodas()).withRel("citas"));
    }

    @PostMapping // Programa una nueva cita; el servicio aplica reglas de negocio.
    public ResponseEntity<EntityModel<CitaMedica>> programarCita(@Valid @RequestBody CitaMedica cita) {
        log.info("POST /api/citas - programando cita para doctor={} paciente={}",
                cita.getDoctorId(), cita.getPacienteId());
        CitaMedica nuevaCita = citaMedicaService.programarCita(cita);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(nuevaCita));
    }

    @PutMapping("/{id}") // Actualización completa de la cita.
    public EntityModel<CitaMedica> actualizar(@PathVariable Long id, @Valid @RequestBody CitaMedica cita) {
        log.info("PUT /api/citas/{}", id);
        return toModel(citaMedicaService.actualizar(id, cita));
    }

    @PutMapping("/{id}/cancelar") // Cambia el estado a CANCELADA validando estado previo.
    public EntityModel<CitaMedica> cancelarCita(@PathVariable Long id) {
        log.info("PUT /api/citas/{}/cancelar", id);
        return toModel(citaMedicaService.cancelarCita(id));
    }

    @DeleteMapping("/{id}") // Baja de la cita; responde 204.
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.warn("DELETE /api/citas/{}", id);
        citaMedicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponibilidad/{doctorId}") // Resumen de disponibilidad agregada del doctor.
    public Map<String, Object> obtenerDisponibilidad(@PathVariable Long doctorId) {
        log.debug("GET /api/citas/disponibilidad/{}", doctorId);
        return citaMedicaService.obtenerDisponibilidad(doctorId);
    }

    @GetMapping("/disponibilidad/{doctorId}/fecha/{fecha}") // Horarios libres del doctor en una fecha.
    public Map<String, Object> obtenerDisponibilidadPorFecha(@PathVariable Long doctorId, @PathVariable String fecha) {
        log.debug("GET /api/citas/disponibilidad/{}/fecha/{}", doctorId, fecha);
        return citaMedicaService.obtenerDisponibilidadPorFecha(doctorId, fecha);
    }
}
