package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad Paciente)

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
@Table(name = "PACIENTE") // Nombre explícito de la tabla: PACIENTE (schema CITAS_APP)
public class Paciente { // Clase que representa a un paciente en la aplicación (POJO mapeado a BD)

    @Id // Este atributo es la clave primaria de la tabla PACIENTE
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "paciente_seq") // Oracle genera el ID desde una secuencia
    @SequenceGenerator(name = "paciente_seq", sequenceName = "PACIENTE_SEQ", allocationSize = 1) // Declara el nombre de la secuencia Oracle y su paso
    @Column(name = "ID") // Mapea a la columna ID de la tabla
    private Long id; // Identificador único del paciente (clave primaria en persistencia)

    @NotBlank(message = "El nombre es obligatorio") // No permite nulo, vacío ni solo espacios
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres") // Largo permitido
    @Column(name = "NOMBRE", nullable = false, length = 50) // Columna NOMBRE: no nula, máximo 50 caracteres
    private String nombre; // Nombre de pila del paciente

    @NotBlank(message = "El apellido es obligatorio") // No permite nulo, vacío ni solo espacios
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres") // Largo permitido
    @Column(name = "APELLIDO", nullable = false, length = 50) // Columna APELLIDO: no nula, máximo 50 caracteres
    private String apellido; // Apellido del paciente

    @NotBlank(message = "El RUT es obligatorio") // No permite nulo, vacío ni solo espacios
    @Pattern(regexp = "^\\d{1,2}(\\.?\\d{3}){2}-[\\dkK]$", message = "El RUT debe tener formato XXXXXXXX-X o XX.XXX.XXX-X") // Acepta RUT chileno con o sin puntos (ej: 15123456-7 o 15.123.456-7)
    @Column(name = "RUT", nullable = false, unique = true, length = 15) // Columna RUT: no nula, única en la tabla
    private String rut; // RUT chileno del paciente (ej: "15123456-7" o "15.123.456-7"), identificador nacional único

    @Pattern(regexp = "^\\+?\\d[\\d\\s]{7,19}$", message = "El teléfono debe contener solo números y espacios (8 a 20 dígitos)") // Valida formato de teléfono
    @Column(name = "TELEFONO", length = 25) // Columna TELEFONO: máximo 25 caracteres
    private String telefono; // Número de teléfono de contacto del paciente

    @Email(message = "El email debe tener un formato válido") // Valida que el texto sea un email
    @Size(max = 100, message = "El email no puede superar 100 caracteres") // Largo máximo permitido
    @Column(name = "EMAIL", length = 100) // Columna EMAIL: máximo 100 caracteres
    private String email; // Correo electrónico del paciente

    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha de nacimiento debe tener formato yyyy-MM-dd") // Valida formato ISO
    @Column(name = "FECHA_NACIMIENTO", length = 10) // Columna FECHA_NACIMIENTO: 10 caracteres (yyyy-MM-dd)
    private String fechaNacimiento; // Fecha de nacimiento en formato String (ej: "1985-03-15")

    @Size(max = 150, message = "La dirección no puede superar 150 caracteres") // Largo máximo permitido
    @Column(name = "DIRECCION", length = 150) // Columna DIRECCION: máximo 150 caracteres
    private String direccion; // Dirección de domicilio del paciente

    public Paciente() { // Constructor sin argumentos (requerido por JPA y Jackson)
    }

    public Paciente(Long id, String nombre, String apellido, String rut, // Constructor con todos los campos
                    String telefono, String email, String fechaNacimiento, String direccion) {
        this.id = id; // Asigna el id recibido al atributo de instancia
        this.nombre = nombre; // Asigna el nombre
        this.apellido = apellido; // Asigna el apellido
        this.rut = rut; // Asigna el RUT chileno
        this.telefono = telefono; // Asigna el teléfono
        this.email = email; // Asigna el correo electrónico
        this.fechaNacimiento = fechaNacimiento; // Asigna la fecha de nacimiento
        this.direccion = direccion; // Asigna la dirección
    }

    public Long getId() { // Getter: expone el valor de id (lectura)
        return id; // Devuelve el identificador almacenado
    }

    public void setId(Long id) { // Setter: permite modificar id desde fuera de la clase
        this.id = id; // Actualiza el campo id con el parámetro
    }

    public String getNombre() { // Getter: expone el nombre del paciente
        return nombre; // Devuelve el nombre almacenado
    }

    public void setNombre(String nombre) { // Setter: permite modificar el nombre
        this.nombre = nombre; // Actualiza el campo nombre con el parámetro
    }

    public String getApellido() { // Getter: expone el apellido del paciente
        return apellido; // Devuelve el apellido almacenado
    }

    public void setApellido(String apellido) { // Setter: permite modificar el apellido
        this.apellido = apellido; // Actualiza el campo apellido con el parámetro
    }

    public String getRut() { // Getter: expone el RUT del paciente
        return rut; // Devuelve el RUT almacenado
    }

    public void setRut(String rut) { // Setter: permite modificar el RUT
        this.rut = rut; // Actualiza el campo rut con el parámetro
    }

    public String getTelefono() { // Getter: expone el teléfono del paciente
        return telefono; // Devuelve el teléfono almacenado
    }

    public void setTelefono(String telefono) { // Setter: permite modificar el teléfono
        this.telefono = telefono; // Actualiza el campo telefono con el parámetro
    }

    public String getEmail() { // Getter: expone el email del paciente
        return email; // Devuelve el correo electrónico almacenado
    }

    public void setEmail(String email) { // Setter: permite modificar el email
        this.email = email; // Actualiza el campo email con el parámetro
    }

    public String getFechaNacimiento() { // Getter: expone la fecha de nacimiento
        return fechaNacimiento; // Devuelve la fecha de nacimiento almacenada
    }

    public void setFechaNacimiento(String fechaNacimiento) { // Setter: permite modificar la fecha de nacimiento
        this.fechaNacimiento = fechaNacimiento; // Actualiza el campo fechaNacimiento con el parámetro
    }

    public String getDireccion() { // Getter: expone la dirección del paciente
        return direccion; // Devuelve la dirección almacenada
    }

    public void setDireccion(String direccion) { // Setter: permite modificar la dirección
        this.direccion = direccion; // Actualiza el campo direccion con el parámetro
    }
}
