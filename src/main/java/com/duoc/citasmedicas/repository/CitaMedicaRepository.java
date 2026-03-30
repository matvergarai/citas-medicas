package com.duoc.citasmedicas.repository;

import com.duoc.citasmedicas.entity.CitaMedica;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class CitaMedicaRepository {

    private final List<CitaMedica> citas = new ArrayList<>();
    private final AtomicLong secuenciaId = new AtomicLong(10);

    @PostConstruct
    public void init() {
        citas.add(new CitaMedica(1L, 1L, 1L, "2026-04-05", "09:00",
                "Control cardiológico anual", "PROGRAMADA", "Paciente con antecedentes de hipertensión"));
        citas.add(new CitaMedica(2L, 2L, 2L, "2026-04-05", "10:30",
                "Revisión de lunares", "PROGRAMADA", "Chequeo preventivo dermatológico"));
        citas.add(new CitaMedica(3L, 3L, 6L, "2026-04-06", "08:30",
                "Control pediátrico", "PROGRAMADA", "Vacunación pendiente"));
        citas.add(new CitaMedica(4L, 5L, 3L, "2026-03-28", "11:00",
                "Dolor en rodilla derecha", "COMPLETADA", "Se indicó radiografía y reposo por 2 semanas"));
        citas.add(new CitaMedica(5L, 6L, 4L, "2026-03-25", "14:00",
                "Control ginecológico", "COMPLETADA", "Resultados de exámenes dentro de rangos normales"));
        citas.add(new CitaMedica(6L, 8L, 5L, "2026-04-07", "09:30",
                "Dolor de cabeza persistente", "PROGRAMADA", "Paciente refiere cefaleas frecuentes"));
        citas.add(new CitaMedica(7L, 1L, 7L, "2026-03-20", "15:00",
                "Evaluación cardíaca", "CANCELADA", "Paciente canceló por motivos personales"));
        citas.add(new CitaMedica(8L, 7L, 8L, "2026-04-08", "10:00",
                "Revisión de agudeza visual", "PROGRAMADA", "Renovación de receta de lentes"));
        citas.add(new CitaMedica(9L, 9L, 9L, "2026-04-10", "08:00",
                "Electrocardiograma de control", "PROGRAMADA", "Seguimiento post-tratamiento"));
        citas.add(new CitaMedica(10L, 10L, 10L, "2026-03-15", "16:00",
                "Control de niño sano", "COMPLETADA", "Desarrollo acorde a la edad"));
    }

    public List<CitaMedica> findAll() {
        return List.copyOf(citas);
    }

    public Optional<CitaMedica> findById(Long id) {
        return citas.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    public CitaMedica save(CitaMedica cita) {
        if (cita.getId() == null) {
            cita.setId(secuenciaId.incrementAndGet());
        }
        citas.add(cita);
        return cita;
    }

    public Optional<CitaMedica> update(Long id, CitaMedica citaActualizada) {
        for (int i = 0; i < citas.size(); i++) {
            if (citas.get(i).getId().equals(id)) {
                citaActualizada.setId(id);
                citas.set(i, citaActualizada);
                return Optional.of(citaActualizada);
            }
        }
        return Optional.empty();
    }

    public List<CitaMedica> findByDoctorId(Long doctorId) {
        return citas.stream()
                .filter(c -> c.getDoctorId().equals(doctorId))
                .collect(Collectors.toList());
    }

    public List<CitaMedica> findByPacienteId(Long pacienteId) {
        return citas.stream()
                .filter(c -> c.getPacienteId().equals(pacienteId))
                .collect(Collectors.toList());
    }

    public List<CitaMedica> findByEstado(String estado) {
        return citas.stream()
                .filter(c -> c.getEstado().equalsIgnoreCase(estado))
                .collect(Collectors.toList());
    }

    public List<CitaMedica> findByDoctorIdAndFecha(Long doctorId, String fecha) {
        return citas.stream()
                .filter(c -> c.getDoctorId().equals(doctorId)
                        && c.getFecha().equals(fecha)
                        && c.getEstado().equals("PROGRAMADA"))
                .collect(Collectors.toList());
    }

    public boolean existsByDoctorIdAndFechaAndHora(Long doctorId, String fecha, String hora) {
        return citas.stream()
                .anyMatch(c -> c.getDoctorId().equals(doctorId)
                        && c.getFecha().equals(fecha)
                        && c.getHora().equals(hora)
                        && c.getEstado().equals("PROGRAMADA"));
    }
}
