package com.empleaconecta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada principal de la aplicación EmpleaConecta.
 *
 * La anotación @SpringBootApplication habilita: - @Configuration: Permite
 * definir beans y configuración general. - @EnableAutoConfiguration: Activa la
 * configuración automática de Spring Boot. - @ComponentScan: Escanea el paquete
 * base para detectar controladores, servicios, repositorios y configuraciones.
 *
 * Al ejecutar el método main(), Spring Boot inicializa: - El contenedor de
 * Spring (IoC) - La configuración de seguridad, JPA, servicios y controladores
 * - El servidor embebido (Tomcat)
 *
 * Desde este punto se arranca toda la lógica de la aplicación.
 */

@SpringBootApplication
public class EmpleaConectaApplication {

	public static void main(String[] args) {
		/**
		 * Método principal que lanza la aplicación.
		 * 
		 * @param args argumentos de línea de comandos opcionales.
		 */
		SpringApplication.run(EmpleaConectaApplication.class, args);
	}
}
