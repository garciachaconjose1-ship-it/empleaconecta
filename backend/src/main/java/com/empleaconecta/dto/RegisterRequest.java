package com.empleaconecta.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO utilizado durante el registro de usuarios (candidatos o empresas).
 * Contiene los datos mínimos requeridos para crear una cuenta en el sistema.
 *
 * Este objeto se valida automáticamente gracias a las anotaciones de Bean
 * Validation. Se utiliza en AuthController - register() para procesar nuevas
 * altas.
 */
public class RegisterRequest {

	/** Email del usuario. Debe ser válido y no puede estar vacío. */
	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	private String email;

	/** Contraseña introducida por el usuario. Requiere mínimo 6 caracteres. */
	@NotBlank(message = "Password is required")
	@Size(min = 6, message = "Password must be at least 6 characters")
	private String password;

	/** Nombre del usuario. Obligatorio. */
	@NotBlank(message = "First name is required")
	private String firstName;

	/** Apellido del usuario. Obligatorio. */
	@NotBlank(message = "Last name is required")
	private String lastName;

	/** Teléfono opcional del usuario. Puede ser null. */
	private String phone;

	/**
	 * Rol asignado al nuevo usuario. Valores permitidos: "CANDIDATE" o "COMPANY".
	 * El sistema asignará automáticamente el ROLE_ correspondiente.
	 */
	@NotBlank(message = "Role is required")
	private String role;

	/** Constructor vacío */
	public RegisterRequest() {
	}

	/**
	 * Constructor completo
	 */
	public RegisterRequest(String email, String password, String firstName, String lastName, String phone,
			String role) {
		this.email = email;
		this.password = password;
		this.firstName = firstName;
		this.lastName = lastName;
		this.phone = phone;
		this.role = role;
	}

	// Getters / Setters estándar ---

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

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;

		RegisterRequest that = (RegisterRequest) o;

		if (email != null ? !email.equals(that.email) : that.email != null)
			return false;
		if (password != null ? !password.equals(that.password) : that.password != null)
			return false;
		if (firstName != null ? !firstName.equals(that.firstName) : that.firstName != null)
			return false;
		if (lastName != null ? !lastName.equals(that.lastName) : that.lastName != null)
			return false;
		if (phone != null ? !phone.equals(that.phone) : that.phone != null)
			return false;
		return role != null ? role.equals(that.role) : that.role == null;
	}

	@Override
	public int hashCode() {
		int result = email != null ? email.hashCode() : 0;
		result = 31 * result + (password != null ? password.hashCode() : 0);
		result = 31 * result + (firstName != null ? firstName.hashCode() : 0);
		result = 31 * result + (lastName != null ? lastName.hashCode() : 0);
		result = 31 * result + (phone != null ? phone.hashCode() : 0);
		result = 31 * result + (role != null ? role.hashCode() : 0);
		return result;
	}

	@Override
	public String toString() {
		return "RegisterRequest{" + "email='" + email + '\'' + ", password='[PROTECTED]'" + ", firstName='" + firstName
				+ '\'' + ", lastName='" + lastName + '\'' + ", phone='" + phone + '\'' + ", role='" + role + '\'' + '}';
	}
}
