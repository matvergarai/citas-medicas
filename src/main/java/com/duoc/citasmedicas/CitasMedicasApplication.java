package com.duoc.citasmedicas; // Paquete raíz del microservicio de citas médicas

import org.springframework.boot.SpringApplication; // Punto de entrada para arrancar una app Spring Boot
import org.springframework.boot.autoconfigure.SpringBootApplication; // Activa autoconfiguración, escaneo de componentes y configuración propia de Spring Boot

@SpringBootApplication // Marca la clase como aplicación Spring Boot (equivale a @Configuration + @EnableAutoConfiguration + @ComponentScan)
public class CitasMedicasApplication { // Clase principal desde la que se inicia el servidor embebido y el contexto Spring

    public static void main(String[] args) { // Método estándar de Java: arranque del programa
        SpringApplication.run(CitasMedicasApplication.class, args); // Crea el contexto de aplicación, registra beans y levanta Tomcat en el puerto 8081
    }
}
