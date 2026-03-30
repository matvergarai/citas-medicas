package com.duoc.citasmedicas.controller;

import com.duoc.citasmedicas.entity.CitaMedica;
import com.duoc.citasmedicas.service.CitaMedicaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
public class CitaMedicaController {

    private final CitaMedicaService citaMedicaService;

    public CitaMedicaController(CitaMedicaService citaMedicaService) {
        this.citaMedicaService = citaMedicaService;
    }

    @GetMapping
    public List<CitaMedica> obtenerTodas() {
        return citaMedicaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitaMedica> obtenerPorId(@PathVariable Long id) {
        return citaMedicaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/doctor/{doctorId}")
    public List<CitaMedica> obtenerPorDoctorId(@PathVariable Long doctorId) {
        return citaMedicaService.obtenerPorDoctorId(doctorId);
    }

    @GetMapping("/paciente/{pacienteId}")
    public List<CitaMedica> obtenerPorPacienteId(@PathVariable Long pacienteId) {
        return citaMedicaService.obtenerPorPacienteId(pacienteId);
    }

    @GetMapping("/estado/{estado}")
    public List<CitaMedica> obtenerPorEstado(@PathVariable String estado) {
        return citaMedicaService.obtenerPorEstado(estado);
    }

    // --- Programación de nuevas citas ---

    @PostMapping
    public ResponseEntity<?> programarCita(@RequestBody CitaMedica cita) {
        try {
            CitaMedica nuevaCita = citaMedicaService.programarCita(cita);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCita);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- Cancelación de citas ---

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarCita(@PathVariable Long id) {
        try {
            CitaMedica citaCancelada = citaMedicaService.cancelarCita(id);
            return ResponseEntity.ok(citaCancelada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // --- Consulta de disponibilidad ---

    @GetMapping("/disponibilidad/{doctorId}")
    public ResponseEntity<Map<String, Object>> obtenerDisponibilidad(@PathVariable Long doctorId) {
        Map<String, Object> disponibilidad = citaMedicaService.obtenerDisponibilidad(doctorId);
        if (disponibilidad.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(disponibilidad);
    }

    @GetMapping("/disponibilidad/{doctorId}/fecha/{fecha}")
    public ResponseEntity<?> obtenerDisponibilidadPorFecha(
            @PathVariable Long doctorId, @PathVariable String fecha) {
        try {
            Map<String, Object> disponibilidad = citaMedicaService.obtenerDisponibilidadPorFecha(doctorId, fecha);
            return ResponseEntity.ok(disponibilidad);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
