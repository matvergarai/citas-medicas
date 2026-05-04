package com.duoc.citasmedicas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // Habilita autoconfiguración, component scan y configuración Spring Boot.
public class CitasMedicasApplication {

    public static void main(String[] args) {
        SpringApplication.run(CitasMedicasApplication.class, args); // Levanta el contexto y el servidor embebido (puerto 8081).
    }
}
