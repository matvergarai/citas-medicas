package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad Doctor)

import jakarta.persistence.Column; // Mapea un atributo Java a una columna específica de la tabla
import jakarta.persistence.Entity; // Marca la clase como entidad JPA (se persiste en base de datos)
import jakarta.persistence.GeneratedValue; // Indica que el valor de la clave primaria se genera automáticamente
import jakarta.persistence.GenerationType; // Estrategia de generación (en Oracle usamos SEQUENCE)
import jakarta.persistence.Id; // Señala el atributo que actúa como clave primaria (PK)
import jakarta.persistence.SequenceGenerator; // Define el nombre de la secuencia Oracle que genera los IDs
import jakarta.persistence.Table; // Permite personalizar el nombre de la tabla en la base de datos
import jakarta.validation.constraints.Email; // Valida que la cadena tenga formato de correo electrónico
import jakarta.validation.constraints.NotBlank; // Valida que el campo no sea nulo, vacío ni solo espacios
import jakarta.validation.constraints.Pattern; // Valida que el campo cumpla una expresión regular
import jakarta.validation.constraints.Size; // Valida el largo mínimo/máximo de una cadena

@Entity // Indica a Hibernate/JPA que esta clase se mapea a una tabla y se persiste en Oracle
@Table(name = "DOCTOR") // Nombre explícito de la tabla: DOCTOR (schema CITAS_APP)
public class Doctor { // Clase que representa a un doctor/médico en la aplicación (POJO mapeado a BD)

    @Id // Este atributo es la clave primaria de la tabla DOCTOR
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "doctor_seq") // Oracle genera el ID desde una secuencia
    @SequenceGenerator(name = "doctor_seq", sequenceName = "DOCTOR_SEQ", allocationSize = 1) // Declara el nombre de la secuencia Oracle y su paso
    @Column(name = "ID") // Mapea a la columna ID de la tabla
    private Long id; // Identificador único del doctor (clave primaria en persistencia)

    @NotBlank(message = "El nombre es obligatorio") // No permite nulo, vacío ni solo espacios
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres") // Largo permitido
    @Column(name = "NOMBRE", nullable = false, length = 50) // Columna NOMBRE: no nula, máximo 50 caracteres
    private String nombre; // Nombre de pila del doctor

    @NotBlank(message = "El apellido es obligatorio") // No permite nulo, vacío ni solo espacios
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres") // Largo permitido
    @Column(name = "APELLIDO", nullable = false, length = 50) // Columna APELLIDO: no nula, máximo 50 caracteres
    private String apellido; // Apellido del doctor

    @NotBlank(message = "La especialidad es obligatoria") // No permite nulo, vacío ni solo espacios
    @Size(max = 60, message = "La especialidad no puede superar 60 caracteres") // Largo máximo permitido
    @Column(name = "ESPECIALIDAD", nullable = false, length = 60) // Columna ESPECIALIDAD: no nula, máximo 60
    private String especialidad; // Especialidad médica (ej: Cardiología, Pediatría, Neurología)

    @Pattern(regexp = "^\\+?\\d[\\d\\s]{7,19}$", message = "El teléfono debe contener solo números y espacios (8 a 20 dígitos)") // Valida formato de teléfono
    @Column(name = "TELEFONO", length = 25) // Columna TELEFONO: máximo 25 caracteres
    private String telefono; // Número de teléfono de contacto del doctor

    @Email(message = "El email debe tener un formato válido") // Valida que el texto sea un email
    @Size(max = 100, message = "El email no puede superar 100 caracteres") // Largo máximo permitido
    @Column(name = "EMAIL", length = 100) // Columna EMAIL: máximo 100 caracteres
    private String email; // Correo electrónico institucional del doctor

    @Size(max = 50, message = "El consultorio no puede superar 50 caracteres") // Largo máximo permitido
    @Column(name = "CONSULTORIO", length = 50) // Columna CONSULTORIO: máximo 50 caracteres
    private String consultorio; // Identificación del consultorio asignado (ej: "Consultorio 101")

    @Column(name = "DISPONIBLE", nullable = false) // Columna DISPONIBLE: no nula (NUMBER(1) en Oracle)
    private boolean disponible; // Indica si el doctor está disponible para atender citas (true = disponible)

    public Doctor() { // Constructor sin argumentos (requerido por JPA y Jackson)
    }

    public Doctor(Long id, String nombre, String apellido, String especialidad, // Constructor con todos los campos
                  String telefono, String email, String consultorio, boolean disponible) {
        this.id = id; // Asigna el id recibido al atributo de instancia
        this.nombre = nombre; // Asigna el nombre
        this.apellido = apellido; // Asigna el apellido
        this.especialidad = especialidad; // Asigna la especialidad médica
        this.telefono = telefono; // Asigna el teléfono
        this.email = email; // Asigna el correo electrónico
        this.consultorio = consultorio; // Asigna el consultorio
        this.disponible = disponible; // Asigna el estado de disponibilidad
    }

    public Long getId() { // Getter: expone el valor de id (lectura)
        return id; // Devuelve el identificador almacenado
    }

    public void setId(Long id) { // Setter: permite modificar id desde fuera de la clase
        this.id = id; // Actualiza el campo id con el parámetro
    }

    public String getNombre() { // Getter: expone el nombre del doctor
        return nombre; // Devuelve el nombre almacenado
    }

    public void setNombre(String nombre) { // Setter: permite modificar el nombre
        this.nombre = nombre; // Actualiza el campo nombre con el parámetro
    }

    public String getApellido() { // Getter: expone el apellido del doctor
        return apellido; // Devuelve el apellido almacenado
    }

    public void setApellido(String apellido) { // Setter: permite modificar el apellido
        this.apellido = apellido; // Actualiza el campo apellido con el parámetro
    }

    public String getEspecialidad() { // Getter: expone la especialidad médica
        return especialidad; // Devuelve la especialidad almacenada
    }

    public void setEspecialidad(String especialidad) { // Setter: permite modificar la especialidad
        this.especialidad = especialidad; // Actualiza el campo especialidad con el parámetro
    }

    public String getTelefono() { // Getter: expone el teléfono del doctor
        return telefono; // Devuelve el teléfono almacenado
    }

    public void setTelefono(String telefono) { // Setter: permite modificar el teléfono
        this.telefono = telefono; // Actualiza el campo telefono con el parámetro
    }

    public String getEmail() { // Getter: expone el email del doctor
        return email; // Devuelve el correo electrónico almacenado
    }

    public void setEmail(String email) { // Setter: permite modificar el email
        this.email = email; // Actualiza el campo email con el parámetro
    }

    public String getConsultorio() { // Getter: expone el consultorio asignado
        return consultorio; // Devuelve el consultorio almacenado
    }

    public void setConsultorio(String consultorio) { // Setter: permite modificar el consultorio
        this.consultorio = consultorio; // Actualiza el campo consultorio con el parámetro
    }

    public boolean isDisponible() { // Getter booleano: indica si el doctor está disponible
        return disponible; // Devuelve true si puede atender citas, false en caso contrario
    }

    public void setDisponible(boolean disponible) { // Setter: permite cambiar la disponibilidad del doctor
        this.disponible = disponible; // Actualiza el campo disponible con el parámetro
    }
}
