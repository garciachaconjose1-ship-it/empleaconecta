package com.empleaconecta.exception;

/**
 * Excepción personalizada para representar errores de solicitud inválida (HTTP 400).
 *
 * Esta excepción se utiliza cuando el usuario envía datos incorrectos,
 * inconsistentes o incompletos, y evita mezclar estos casos con otras
 * excepciones genéricas como IllegalArgumentException.
 *
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

