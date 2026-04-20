package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad CitaMedica)

import jakarta.persistence.Column; // Mapea un atributo Java a una columna específica de la tabla
import jakarta.persistence.Entity; // Marca la clase como entidad JPA (se persiste en base de datos)
import jakarta.persistence.GeneratedValue; // Indica que el valor de la clave primaria se genera automáticamente
import jakarta.persistence.GenerationType; // Estrategia de generación (en Oracle usamos SEQUENCE)
import jakarta.persistence.Id; // Señala el atributo que actúa como clave primaria (PK)
import jakarta.persistence.SequenceGenerator; // Define el nombre de la secuencia Oracle que genera los IDs
import jakarta.persistence.Table; // Permite personalizar el nombre de la tabla en la base de datos
import jakarta.validation.constraints.NotBlank; // Valida que el campo no sea nulo, vacío ni solo espacios
import jakarta.validation.constraints.NotNull; // Valida que el campo no sea nulo
import jakarta.validation.constraints.Pattern; // Valida que el campo cumpla una expresión regular
import jakarta.validation.constraints.Size; // Valida el largo mínimo/máximo de una cadena

@Entity // Indica a Hibernate/JPA que esta clase se mapea a una tabla y se persiste en Oracle
@Table(name = "CITA_MEDICA") // Nombre explícito de la tabla: CITA_MEDICA (schema CITAS_APP)
public class CitaMedica { // Clase que representa una cita médica en la aplicación (POJO mapeado a BD)

    @Id // Este atributo es la clave primaria de la tabla CITA_MEDICA
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cita_seq") // Oracle genera el ID desde una secuencia
    @SequenceGenerator(name = "cita_seq", sequenceName = "CITA_MEDICA_SEQ", allocationSize = 1) // Declara el nombre de la secuencia Oracle y su paso
    @Column(name = "ID") // Mapea a la columna ID de la tabla
    private Long id; // Identificador único de la cita médica (clave primaria en persistencia)

    @NotNull(message = "El ID del doctor es obligatorio") // No permite nulo
    @Column(name = "DOCTOR_ID", nullable = false) // Columna DOCTOR_ID: no nula (clave foránea lógica a DOCTOR.ID)
    private Long doctorId; // Referencia al identificador del doctor que atiende la cita

    @NotNull(message = "El ID del paciente es obligatorio") // No permite nulo
    @Column(name = "PACIENTE_ID", nullable = false) // Columna PACIENTE_ID: no nula (clave foránea lógica a PACIENTE.ID)
    private Long pacienteId; // Referencia al identificador del paciente que asiste a la cita

    @NotBlank(message = "La fecha es obligatoria") // No permite nulo, vacío ni solo espacios
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha debe tener formato yyyy-MM-dd") // Valida formato ISO
    @Column(name = "FECHA", nullable = false, length = 10) // Columna FECHA: no nula, 10 caracteres (yyyy-MM-dd)
    private String fecha; // Fecha programada de la cita en formato String (ej: "2026-04-05")

    @NotBlank(message = "La hora es obligatoria") // No permite nulo, vacío ni solo espacios
    @Pattern(regexp = "\\d{2}:\\d{2}", message = "La hora debe tener formato HH:mm") // Valida formato HH:mm
    @Column(name = "HORA", nullable = false, length = 5) // Columna HORA: no nula, 5 caracteres (HH:mm)
    private String hora; // Hora programada de la cita (ej: "09:00")

    @NotBlank(message = "El motivo de la cita es obligatorio") // No permite nulo, vacío ni solo espacios
    @Size(min = 5, max = 200, message = "El motivo debe tener entre 5 y 200 caracteres") // Largo permitido
    @Column(name = "MOTIVO", nullable = false, length = 200) // Columna MOTIVO: no nula, máximo 200 caracteres
    private String motivo; // Razón o motivo de la consulta médica

    @Pattern(regexp = "PROGRAMADA|COMPLETADA|CANCELADA", message = "Estado inválido. Valores permitidos: PROGRAMADA, COMPLETADA, CANCELADA") // Solo acepta estados válidos
    @Column(name = "ESTADO", nullable = false, length = 15) // Columna ESTADO: no nula, máximo 15 caracteres
    private String estado; // Estado actual de la cita (PROGRAMADA, COMPLETADA, CANCELADA)

    @Size(max = 300, message = "Las observaciones no pueden superar 300 caracteres") // Largo máximo permitido
    @Column(name = "OBSERVACIONES", length = 300) // Columna OBSERVACIONES: máximo 300 caracteres
    private String observaciones; // Notas u observaciones adicionales del médico o del sistema

    public CitaMedica() { // Constructor sin argumentos (requerido por JPA y Jackson)
    }

    public CitaMedica(Long id, Long doctorId, Long pacienteId, String fecha, // Constructor con todos los campos
                      String hora, String motivo, String estado, String observaciones) {
        this.id = id; // Asigna el id recibido al atributo de instancia
        this.doctorId = doctorId; // Asigna el identificador del doctor
        this.pacienteId = pacienteId; // Asigna el identificador del paciente
        this.fecha = fecha; // Asigna la fecha de la cita
        this.hora = hora; // Asigna la hora de la cita
        this.motivo = motivo; // Asigna el motivo de la consulta
        this.estado = estado; // Asigna el estado de la cita
        this.observaciones = observaciones; // Asigna las observaciones
    }

    public Long getId() { // Getter: expone el valor de id (lectura)
        return id; // Devuelve el identificador almacenado
    }

    public void setId(Long id) { // Setter: permite modificar id desde fuera de la clase
        this.id = id; // Actualiza el campo id con el parámetro
    }

    public Long getDoctorId() { // Getter: expone el id del doctor asociado a la cita
        return doctorId; // Devuelve el identificador del doctor
    }

    public void setDoctorId(Long doctorId) { // Setter: permite modificar el doctor de la cita
        this.doctorId = doctorId; // Actualiza el campo doctorId con el parámetro
    }

    public Long getPacienteId() { // Getter: expone el id del paciente asociado a la cita
        return pacienteId; // Devuelve el identificador del paciente
    }

    public void setPacienteId(Long pacienteId) { // Setter: permite modificar el paciente de la cita
        this.pacienteId = pacienteId; // Actualiza el campo pacienteId con el parámetro
    }

    public String getFecha() { // Getter: expone la fecha programada de la cita
        return fecha; // Devuelve la fecha almacenada
    }

    public void setFecha(String fecha) { // Setter: permite modificar la fecha de la cita
        this.fecha = fecha; // Actualiza el campo fecha con el parámetro
    }

    public String getHora() { // Getter: expone la hora programada de la cita
        return hora; // Devuelve la hora almacenada
    }

    public void setHora(String hora) { // Setter: permite modificar la hora de la cita
        this.hora = hora; // Actualiza el campo hora con el parámetro
    }

    public String getMotivo() { // Getter: expone el motivo de la consulta
        return motivo; // Devuelve el motivo almacenado
    }

    public void setMotivo(String motivo) { // Setter: permite modificar el motivo de la cita
        this.motivo = motivo; // Actualiza el campo motivo con el parámetro
    }

    public String getEstado() { // Getter: expone el estado actual de la cita
        return estado; // Devuelve el estado almacenado (PROGRAMADA, COMPLETADA, CANCELADA)
    }

    public void setEstado(String estado) { // Setter: permite cambiar el estado de la cita
        this.estado = estado; // Actualiza el campo estado con el parámetro
    }

    public String getObservaciones() { // Getter: expone las observaciones de la cita
        return observaciones; // Devuelve las observaciones almacenadas
    }

    public void setObservaciones(String observaciones) { // Setter: permite modificar las observaciones
        this.observaciones = observaciones; // Actualiza el campo observaciones con el parámetro
    }
}
