package com.empleaconecta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO utilizado para recibir y validar los datos enviados desde el formulario
 * de contacto público. Contiene validaciones para garantizar que la información
 * enviada por un usuario sea coherente y segura antes de almacenarse o
 * procesarse.
 */
public class ContactFormRequest {
	
	/** Nombre del usuario que envía el formulario. */
	@NotBlank(message = "El nombre es requerido")
	@Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
	private String name;
	
	/** Email del remitente; debe ser válido y no puede estar vacío. */
	@NotBlank(message = "El email es requerido")
	@Email(message = "El email debe ser válido")
	@Size(max = 255, message = "El email no puede exceder 255 caracteres")
	private String email;
	
	/**
	 * Tipo de remitente: CANDIDATE, COMPANY o ANONYMOUS. Este campo puede usarse
	 * para categorizar consultas.
	 */
	@NotBlank(message = "El tipo es requerido")
	private String type; 
	
	/** Asunto del mensaje enviado en el formulario. */
	@NotBlank(message = "El asunto es requerido")
	@Size(max = 200, message = "El asunto no puede exceder 200 caracteres")
	private String subject;
	
	/**
	 * Contenido del mensaje, con límites mínimos y máximos para evitar envíos
	 * vacíos o abusivos.
	 */
	@NotBlank(message = "El mensaje es requerido")
	@Size(min = 10, message = "El mensaje debe tener al menos 10 caracteres")
	@Size(max = 5000, message = "El mensaje no puede exceder 5000 caracteres")
	private String message;

	/** Constructor vacío */
	public ContactFormRequest() {
	}

	/**
	 * Constructor completo utilizado cuando se desea crear una instancia
	 * manualmente.
	 */
	public ContactFormRequest(String name, String email, String type, String subject, String message) {
		this.name = name;
		this.email = email;
		this.type = type;
		this.subject = subject;
		this.message = message;
	}

	// Getters y setters estándar.
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
