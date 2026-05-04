package com.duoc.citasmedicas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "DOCTOR") // Mapea la entidad a la tabla DOCTOR en Oracle.
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "doctor_seq")           // PK generada por secuencia Oracle
    @SequenceGenerator(name = "doctor_seq", sequenceName = "DOCTOR_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    @Column(name = "APELLIDO", nullable = false, length = 50)
    private String apellido;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 60, message = "La especialidad no puede superar 60 caracteres")
    @Column(name = "ESPECIALIDAD", nullable = false, length = 60)                           // Ej: Cardiología, Pediatría
    private String especialidad;

    @Pattern(regexp = "^\\+?\\d[\\d\\s]{7,19}$", message = "El teléfono debe contener solo números y espacios (8 a 20 dígitos)")
    @Column(name = "TELEFONO", length = 25)
    private String telefono;

    @Email(message = "El email debe tener un formato válido")
    @Size(max = 100, message = "El email no puede superar 100 caracteres")
    @Column(name = "EMAIL", length = 100)
    private String email;

    @Size(max = 50, message = "El consultorio no puede superar 50 caracteres")
    @Column(name = "CONSULTORIO", length = 50)
    private String consultorio;

    @Column(name = "DISPONIBLE", nullable = false)                                          // NUMBER(1) en Oracle
    private boolean disponible;

    public Doctor() {                                                                       // Constructor requerido por JPA y Jackson
    }

    public Doctor(Long id, String nombre, String apellido, String especialidad,
                  String telefono, String email, String consultorio, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.email = email;
        this.consultorio = consultorio;
        this.disponible = disponible;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getConsultorio() { return consultorio; }
    public void setConsultorio(String consultorio) { this.consultorio = consultorio; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
