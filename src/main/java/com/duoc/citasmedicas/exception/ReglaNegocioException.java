package com.duoc.citasmedicas.exception;

/**
 * Violación de una regla de negocio (doctor no disponible, cita cancelada, horario ocupado, etc.).
 * Mapeada a HTTP 400 por el {@link GlobalExceptionHandler}.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
