package com.empleaconecta.dto;

import java.util.Objects;

/**
 * DTO genérico para enviar un mensaje simple desde la API al cliente. Se
 * utiliza principalmente para respuestas estándar como confirmaciones, avisos o
 * mensajes de error controlados.
 */
public class MessageResponse {

	/** Texto del mensaje enviado al cliente. */
	private String message;

	/** Constructor vacío */
	public MessageResponse() {
	}

	/** Constructor que permite inicializar directamente el mensaje. */
	public MessageResponse(String message) {
		this.message = message;
	}

	// Getter y setter estándar
	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	/** Comparación basada únicamente en el contenido del mensaje. */
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MessageResponse that = (MessageResponse) o;
		return Objects.equals(message, that.message);
	}

	/** Hash generado a partir del mensaje. */
	@Override
	public int hashCode() {
		return Objects.hash(message);
	}

	/** Representación textual simple del objeto. */
	@Override
	public String toString() {
		return "MessageResponse{" + "message='" + message + '\'' + '}';
	}
}
