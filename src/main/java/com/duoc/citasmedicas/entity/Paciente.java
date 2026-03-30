package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad Paciente)

public class Paciente { // Clase que representa a un paciente en la aplicación (POJO / bean)

    private Long id; // Identificador único del paciente (clave primaria en persistencia)
    private String nombre; // Nombre de pila del paciente
    private String apellido; // Apellido del paciente
    private String rut; // RUT chileno del paciente (ej: "12.345.678-9"), identificador nacional único
    private String telefono; // Número de teléfono de contacto del paciente
    private String email; // Correo electrónico del paciente
    private String fechaNacimiento; // Fecha de nacimiento en formato String (ej: "1985-03-15")
    private String direccion; // Dirección de domicilio del paciente

    public Paciente() { // Constructor sin argumentos (requerido por frameworks como JPA/Jackson)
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
