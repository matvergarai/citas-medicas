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
@Table(name = "PACIENTE") // Mapea la entidad a la tabla PACIENTE en Oracle.
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "paciente_seq")          // PK generada por secuencia Oracle
    @SequenceGenerator(name = "paciente_seq", sequenceName = "PACIENTE_SEQ", allocationSize = 1)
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

    @NotBlank(message = "El RUT es obligatorio")
    @Pattern(regexp = "^\\d{1,2}(\\.?\\d{3}){2}-[\\dkK]$", message = "El RUT debe tener formato XXXXXXXX-X o XX.XXX.XXX-X") // Acepta RUT chileno con o sin puntos
    @Column(name = "RUT", nullable = false, unique = true, length = 15)                       // Identificador de negocio único
    private String rut;

    @Pattern(regexp = "^\\+?\\d[\\d\\s]{7,19}$", message = "El teléfono debe contener solo números y espacios (8 a 20 dígitos)")
    @Column(name = "TELEFONO", length = 25)
    private String telefono;

    @Email(message = "El email debe tener un formato válido")
    @Size(max = 100, message = "El email no puede superar 100 caracteres")
    @Column(name = "EMAIL", length = 100)
    private String email;

    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha de nacimiento debe tener formato yyyy-MM-dd")
    @Column(name = "FECHA_NACIMIENTO", length = 10)                                           // Persistida como String ISO (yyyy-MM-dd)
    private String fechaNacimiento;

    @Size(max = 150, message = "La dirección no puede superar 150 caracteres")
    @Column(name = "DIRECCION", length = 150)
    private String direccion;

    public Paciente() {                                                                       // Constructor requerido por JPA y Jackson
    }

    public Paciente(Long id, String nombre, String apellido, String rut,
                    String telefono, String email, String fechaNacimiento, String direccion) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.rut = rut;
        this.telefono = telefono;
        this.email = email;
        this.fechaNacimiento = fechaNacimiento;
        this.direccion = direccion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
