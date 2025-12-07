package com.empleaconecta.exception;

/**
 * Excepción personalizada utilizada para indicar que un recurso solicitado
 * no existe en el sistema.
 * Devuelve una respuesta HTTP 404 (Not Found) en las APIs REST.
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s not found with %s: '%s'", resource, field, value));
    }
}

