package com.empleaconecta.dto;

import java.util.Objects;
import java.util.Set;

/**
 * DTO que representa la respuesta enviada al cliente después de una
 * autenticación exitosa. Contiene el JWT generado, la información básica del
 * usuario autenticado y los roles asociados para manejar permisos en el
 * frontend.
 *
 * Esta respuesta se utiliza principalmente en endpoints de login en la API.
 */
public class AuthResponse {

	/** Token JWT generado para el usuario autenticado. */
	private String token;
	
	/** Tipo de autenticación, por defecto "Bearer" para tokens JWT. */
	private String type = "Bearer";

	/** Identificador único del usuario. */
	private Long id;

	/** Correo electrónico del usuario autenticado. */
	private String email;

	/** Nombre del usuario. */
	private String firstName;

	/** Apellidos del usuario. */
	private String lastName;

	/** Conjunto de roles asignados al usuario (ej.: ROLE_ADMIN, ROLE_CANDIDATE). */
	private Set<String> roles;

	/**
	 * Constructor vacío requerido por frameworks de serialización (Jackson).
	 */
	public AuthResponse() {
	}

	/**
	 * Constructor estándar utilizado cuando no se necesita modificar el tipo de
	 * token.
	 */
	public AuthResponse(String token, Long id, String email, String firstName, String lastName, Set<String> roles) {
		this.token = token;
		this.id = id;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.roles = roles;
	}

	/**
	 * Constructor flexible que permite definir un tipo de token distinto del
	 * estándar.
	 */
	public AuthResponse(String token, String type, Long id, String email, String firstName, String lastName,
			Set<String> roles) {
		this.token = token;
		this.type = type;
		this.id = id;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.roles = roles;
	}

	// Getters y setters estándar

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	/** Devuelve los roles asociados al usuario autenticado. */
	public Set<String> getRoles() {
		return roles;
	}

	/** Establece los roles del usuario. */
	public void setRoles(Set<String> roles) {
		this.roles = roles;
	}

	/**
	 * Compara si dos AuthResponse contienen la misma información.
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		AuthResponse that = (AuthResponse) o;
		return Objects.equals(token, that.token) && Objects.equals(type, that.type) && Objects.equals(id, that.id)
				&& Objects.equals(email, that.email) && Objects.equals(firstName, that.firstName)
				&& Objects.equals(lastName, that.lastName) && Objects.equals(roles, that.roles);
	}

	/**
	 * Genera un hash basado en la información del usuario autenticado.
	 */
	@Override
	public int hashCode() {
		return Objects.hash(token, type, id, email, firstName, lastName, roles);
	}

	/**
	 * Representación en texto. Oculta el token por seguridad.
	 */
	@Override
	public String toString() {
		return "AuthResponse{" + "token='[PROTECTED]'" + ", type='" + type + '\'' + ", id=" + id + ", email='" + email
				+ '\'' + ", firstName='" + firstName + '\'' + ", lastName='" + lastName + '\'' + ", roles=" + roles
				+ '}';
	}
}
