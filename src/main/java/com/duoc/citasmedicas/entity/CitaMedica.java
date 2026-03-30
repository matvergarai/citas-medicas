package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad CitaMedica)

public class CitaMedica { // Clase que representa una cita médica en la aplicación (POJO / bean)

    private Long id; // Identificador único de la cita médica (clave primaria en persistencia)
    private Long doctorId; // Referencia al identificador del doctor que atiende la cita
    private Long pacienteId; // Referencia al identificador del paciente que asiste a la cita
    private String fecha; // Fecha programada de la cita en formato String (ej: "2026-04-05")
    private String hora; // Hora programada de la cita (ej: "09:00")
    private String motivo; // Razón o motivo de la consulta médica
    private String estado; // Estado actual de la cita (PROGRAMADA, COMPLETADA, CANCELADA)
    private String observaciones; // Notas u observaciones adicionales del médico o del sistema

    public CitaMedica() { // Constructor sin argumentos (requerido por frameworks como JPA/Jackson)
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
