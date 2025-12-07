package com.empleaconecta.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
/**
 * DTO utilizado para recibir las respuestas que un usuario envía
 * al completar un cuestionario de satisfacción.
 */
public class SubmitSurveyResponseRequest {
    
    /** 
     * Mapa que contiene las respuestas del usuario. La estructura: questionId - respuesta
     */
    @NotNull(message = "Las respuestas son requeridas")
    private Map<String, Object> responses; 

    /** Constructor vacío */
    public SubmitSurveyResponseRequest() {
    }

    public Map<String, Object> getResponses() {
        return responses;
    }

    public void setResponses(Map<String, Object> responses) {
        this.responses = responses;
    }
}

