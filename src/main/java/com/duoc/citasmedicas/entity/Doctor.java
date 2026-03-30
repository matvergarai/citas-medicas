package com.duoc.citasmedicas.entity; // Paquete donde vive el modelo de dominio (entidad Doctor)

public class Doctor { // Clase que representa a un doctor/médico en la aplicación (POJO / bean)

    private Long id; // Identificador único del doctor (clave primaria en persistencia)
    private String nombre; // Nombre de pila del doctor
    private String apellido; // Apellido del doctor
    private String especialidad; // Especialidad médica (ej: Cardiología, Pediatría, Neurología)
    private String telefono; // Número de teléfono de contacto del doctor
    private String email; // Correo electrónico institucional del doctor
    private String consultorio; // Identificación del consultorio asignado (ej: "Consultorio 101")
    private boolean disponible; // Indica si el doctor está disponible para atender citas (true = disponible)

    public Doctor() { // Constructor sin argumentos (requerido por frameworks como JPA/Jackson)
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
