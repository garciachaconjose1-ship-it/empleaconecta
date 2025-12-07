package com.empleaconecta.controller;

import com.empleaconecta.dto.AuthResponse;
import com.empleaconecta.dto.LoginRequest;
import com.empleaconecta.dto.MessageResponse;
import com.empleaconecta.dto.RegisterRequest;
import com.empleaconecta.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST encargado de la autenticación de usuarios.
 *
 *
 * Proporciona endpoints para: 
 * - Iniciar sesión (login) 
 * - Registrarse en la plataforma (register) 
 * - Cerrar sesión (logout)
 *
 * Este controlador no devuelve vistas Thymeleaf, sino respuestas JSON, ya que
 * es consumido por el frontend mediante peticiones AJAX/Fetch.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

	@Autowired
	private AuthService authService;

	/**
	 * Endpoint para iniciar sesión.
	 *
	 * Recibe un JSON con email y contraseña, validado mediante @Valid y
	 * LoginRequest. 
	 * Delegamos la lógica completa de autenticación en AuthService.
	 *
	 * Si las credenciales son correctas, se devuelve un AuthResponse con: 
	 * - Datos del usuario 
	 * - Token JWT para autenticación en las siguientes peticiones
	 */

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
		AuthResponse response = authService.login(loginRequest);
		return ResponseEntity.ok(response);
	}

	/**
	 * Endpoint para registrar un usuario en el sistema.
	 *
	 * Recibe los datos de registro validados mediante RegisterRequest: 
	 * - Nombre, apellido(s), email, contraseña...
	 *
	 * AuthService realiza: 
	 * - Comprobación de email existente 
	 * - Creación del usuario
	 * - Asignación de rol por defecto (normalmente ROLE_CANDIDATE) 
	 * - Generación del token JWT inicial
	 *
	 * Devuelve un AuthResponse igual que en login.
	 */
	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
		AuthResponse response = authService.register(registerRequest);
		return ResponseEntity.ok(response);
	}

	/**
	 * Endpoint para cerrar sesión.
	 * 
	 * Como el sistema usa autenticación basada en JWT, el "logout" no invalida
	 * token en servidor (stateless), simplemente es informativo.
	 *
	 * El cliente (frontend) debe borrar el token localmente.
	 */
	@PostMapping("/logout")
	public ResponseEntity<MessageResponse> logout() {
		return ResponseEntity.ok(new MessageResponse("Logout successful"));
	}
}
