package com.empleaconecta.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuración general de la aplicación.
 *
 * Esta clase habilita la auditoría JPA y actúa como punto central para añadir
 * futuras configuraciones globales cuando el proyecto lo requiera.
 */
@Configuration
@EnableJpaAuditing
public class AppConfig {
	// Configuraciones generales de la aplicación
}
