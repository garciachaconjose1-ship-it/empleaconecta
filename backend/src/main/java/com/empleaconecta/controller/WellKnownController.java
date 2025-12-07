package com.empleaconecta.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/**
 * Controlador destinado a manejar peticiones automáticas a rutas del estándar
 * ".well-known". 
 *
 * Objetivo principal:
 *  - Evitar errores 500 en el servidor cuando llegan solicitudes inesperadas.
 *  - Responder con 404 silencioso en lugar de generar excepciones o logs innecesarios.
 */
@RestController
@RequestMapping("/.well-known")
public class WellKnownController {

    /**
     * Maneja todas las solicitudes a .well-known/** y devuelve 404 silenciosamente
     * Esto evita errores 500 cuando Chrome DevTools u otros servicios buscan
     * archivos de configuración en esta ruta estándar.
     */
    @GetMapping("/**")
    public ResponseEntity<Void> handleWellKnown() {
        return ResponseEntity.notFound().build();
    }
}

