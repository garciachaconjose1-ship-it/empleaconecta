package com.empleaconecta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO utilizado para recibir las credenciales del usuario en el proceso de login. 
 * Incluye validaciones mínimas para asegurar que los datos enviados
 * desde el cliente son correctos antes de iniciar el proceso de autenticación.
 */
public class LoginRequest {

	/** Email del usuario que intenta iniciar sesión; obligatorio y válido. */
	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	private String email;

	/** Contraseña del usuario; obligatoria. */
	@NotBlank(message = "Password is required")
	private String password;

	/** Constructor vacío */
	public LoginRequest() {
	}

	/** Constructor completo para crear la instancia manualmente si es necesario. */
	public LoginRequest(String email, String password) {
		this.email = email;
		this.password = password;
	}

	// Getters y setters estándar
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	/** Comparación basada en email y password */
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;

		LoginRequest that = (LoginRequest) o;

		if (email != null ? !email.equals(that.email) : that.email != null)
			return false;
		return password != null ? password.equals(that.password) : that.password == null;
	}

	/** Hash basado en email y password. */
	@Override
	public int hashCode() {
		int result = email != null ? email.hashCode() : 0;
		result = 31 * result + (password != null ? password.hashCode() : 0);
		return result;
	}

	/**
	 * Representación como texto del DTO. La contraseña se oculta por motivos de
	 * seguridad.
	 */
	@Override
	public String toString() {
		return "LoginRequest{" + "email='" + email + '\'' + ", password='[PROTECTED]'" + '}';
	}
}
