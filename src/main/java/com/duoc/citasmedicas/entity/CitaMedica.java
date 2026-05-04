package com.duoc.citasmedicas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CITA_MEDICA") // Mapea la entidad a la tabla CITA_MEDICA en Oracle.
public class CitaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cita_seq")
    @SequenceGenerator(name = "cita_seq", sequenceName = "CITA_MEDICA_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @NotNull(message = "El ID del doctor es obligatorio")
    @Column(name = "DOCTOR_ID", nullable = false)                                          // FK lógica a DOCTOR.ID
    private Long doctorId;

    @NotNull(message = "El ID del paciente es obligatorio")
    @Column(name = "PACIENTE_ID", nullable = false)                                        // FK lógica a PACIENTE.ID
    private Long pacienteId;

    @NotBlank(message = "La fecha es obligatoria")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha debe tener formato yyyy-MM-dd")
    @Column(name = "FECHA", nullable = false, length = 10)                                 // ISO yyyy-MM-dd
    private String fecha;

    @NotBlank(message = "La hora es obligatoria")
    @Pattern(regexp = "\\d{2}:\\d{2}", message = "La hora debe tener formato HH:mm")
    @Column(name = "HORA", nullable = false, length = 5)                                   // HH:mm
    private String hora;

    @NotBlank(message = "El motivo de la cita es obligatorio")
    @Size(min = 5, max = 200, message = "El motivo debe tener entre 5 y 200 caracteres")
    @Column(name = "MOTIVO", nullable = false, length = 200)
    private String motivo;

    @Pattern(regexp = "PROGRAMADA|COMPLETADA|CANCELADA", message = "Estado inválido. Valores permitidos: PROGRAMADA, COMPLETADA, CANCELADA")
    @Column(name = "ESTADO", nullable = false, length = 15)                                // Estados válidos del flujo de la cita
    private String estado;

    @Size(max = 300, message = "Las observaciones no pueden superar 300 caracteres")
    @Column(name = "OBSERVACIONES", length = 300)
    private String observaciones;

    public CitaMedica() {                                                                  // Constructor requerido por JPA y Jackson
    }

    public CitaMedica(Long id, Long doctorId, Long pacienteId, String fecha,
                      String hora, String motivo, String estado, String observaciones) {
        this.id = id;
        this.doctorId = doctorId;
        this.pacienteId = pacienteId;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
        this.observaciones = observaciones;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
