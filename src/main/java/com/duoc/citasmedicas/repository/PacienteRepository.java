package com.duoc.citasmedicas.repository; // Paquete de la capa de acceso a datos (repositorio de pacientes)

import com.duoc.citasmedicas.entity.Paciente; // Modelo que persiste/consulta este repositorio
import jakarta.annotation.PostConstruct; // Marca un método a ejecutar tras construir el bean de Spring
import org.springframework.stereotype.Repository; // Registra la clase como componente de persistencia en el contexto Spring

import java.util.ArrayList; // Lista redimensionable para almacenar los pacientes en memoria
import java.util.List; // Interfaz de colección ordenada devuelta por findAll
import java.util.Optional; // Contenedor que puede tener o no un Paciente (evita null en findById)

@Repository // Spring crea una instancia única y la inyecta donde se necesite el repositorio
public class PacienteRepository { // Implementación en memoria (no usa base de datos en este ejemplo)

    private final List<Paciente> pacientes = new ArrayList<>(); // Lista mutable pero la referencia del campo es final

    @PostConstruct // Se ejecuta una vez después del constructor y de inyectar dependencias
    public void init() { // Carga datos de ejemplo (10 pacientes chilenos) al arrancar la aplicación
        pacientes.add(new Paciente(1L, "Juan", "Martínez", "12.345.678-9", // Paciente 1: Santiago
                "+56 9 1111 2222", "juan.martinez@gmail.com", "1985-03-15", "Av. Providencia 1234, Santiago"));
        pacientes.add(new Paciente(2L, "Camila", "Rojas", "13.456.789-0", // Paciente 2: Providencia
                "+56 9 2222 3333", "camila.rojas@gmail.com", "1990-07-22", "Los Leones 567, Providencia"));
        pacientes.add(new Paciente(3L, "Diego", "Herrera", "14.567.890-1", // Paciente 3: Ñuñoa
                "+56 9 3333 4444", "diego.herrera@gmail.com", "1978-11-08", "Irarrázaval 890, Ñuñoa"));
        pacientes.add(new Paciente(4L, "Isidora", "Torres", "15.678.901-2", // Paciente 4: Las Condes
                "+56 9 4444 5555", "isidora.torres@gmail.com", "1995-01-30", "Apoquindo 4500, Las Condes"));
        pacientes.add(new Paciente(5L, "Tomás", "Silva", "16.789.012-3", // Paciente 5: San Miguel
                "+56 9 5555 6666", "tomas.silva@gmail.com", "1982-06-12", "Gran Avenida 3210, San Miguel"));
        pacientes.add(new Paciente(6L, "Antonia", "Morales", "17.890.123-4", // Paciente 6: Macul
                "+56 9 6666 7777", "antonia.morales@gmail.com", "2000-09-25", "Vicuña Mackenna 2100, Macul"));
        pacientes.add(new Paciente(7L, "Matías", "Contreras", "18.901.234-5", // Paciente 7: Maipú
                "+56 9 7777 8888", "matias.contreras@gmail.com", "1988-04-17", "Pajaritos 3456, Maipú"));
        pacientes.add(new Paciente(8L, "Javiera", "Espinoza", "19.012.345-6", // Paciente 8: Santiago Centro
                "+56 9 8888 9999", "javiera.espinoza@gmail.com", "1993-12-03", "Av. Matta 789, Santiago Centro"));
        pacientes.add(new Paciente(9L, "Nicolás", "Fuentes", "20.123.456-7", // Paciente 9: Providencia
                "+56 9 9999 0000", "nicolas.fuentes@gmail.com", "1975-08-20", "Pedro de Valdivia 1500, Providencia"));
        pacientes.add(new Paciente(10L, "Fernanda", "Castillo", "11.234.567-8", // Paciente 10: Peñalolén
                "+56 9 1010 2020", "fernanda.castillo@gmail.com", "1998-05-11", "Tobalaba 2800, Peñalolén"));
    }

    public List<Paciente> findAll() { // Devuelve todos los pacientes almacenados
        return List.copyOf(pacientes); // Lista inmutable: no se puede modificar la colección desde fuera
    }

    public Optional<Paciente> findById(Long id) { // Busca un paciente por su identificador
        return pacientes.stream() // Convierte la lista en un flujo para operaciones funcionales
                .filter(p -> p.getId().equals(id)) // Conserva solo el elemento cuyo id coincide con el parámetro
                .findFirst(); // Obtiene el primero que cumple el filtro, o Optional vacío si no hay ninguno
    }

    public Optional<Paciente> findByRut(String rut) { // Busca un paciente por su RUT chileno
        return pacientes.stream() // Convierte la lista en un flujo funcional
                .filter(p -> p.getRut().equals(rut)) // Filtra por coincidencia exacta del RUT
                .findFirst(); // Devuelve el primer paciente encontrado, o vacío si no existe
    }
}
