package com.empleaconecta.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler
 *
 * Maneja excepciones globales para todos los controladores REST. Permite
 * centralizar el tratamiento de errores y devolver respuestas JSON coherentes y
 * estructuradas a los clientes (web o API).
 *
 * Se aplica automáticamente a todos los controladores gracias a la
 * anotación @RestControllerAdvice.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
	/**
	 * Maneja excepciones de tipo ResourceNotFoundException (404). Se utiliza cuando
	 * un recurso solicitado no existe en la base de datos.
	 */

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex,
			WebRequest request) {

		ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), // Código HTTP 404
				ex.getMessage(), LocalDateTime.now(), request.getDescription(false));

		return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	/**
	 * Maneja excepciones de tipo BadRequestException (400). Se utiliza cuando hay
	 * errores de validación lógica o de negocio.
	 */

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex, WebRequest request) {

		ErrorResponse error = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), LocalDateTime.now(),
				request.getDescription(false));

		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	/**
	 * Maneja credenciales inválidas en autenticación (401).
	 */

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException ex, WebRequest request) {

		ErrorResponse error = new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Invalid email or password",
				LocalDateTime.now(), request.getDescription(false));

		return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}

	/**
	 * Maneja errores de validación de campos en DTOs (400). Este método captura
	 * todas las anotaciones @Valid que fallen y devuelve los campos con sus
	 * mensajes de error.
	 */

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {

		ErrorResponse error = new ErrorResponse(HttpStatus.FORBIDDEN.value(), "Access denied", LocalDateTime.now(),
				request.getDescription(false));

		return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {

		Map<String, Object> response = new HashMap<>();
		Map<String, String> errors = new HashMap<>();

		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});

		response.put("status", HttpStatus.BAD_REQUEST.value());
		response.put("errors", errors); // Lista de errores de validación
		response.put("timestamp", LocalDateTime.now());

		return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
	}

	/**
	 * Manejo de errores cuando una ruta o recurso estático no existe (404).
	 * 
	 */

	@ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class })
	public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(Exception ex, WebRequest request) {

		String path = request.getDescription(false).replace("uri=", "");

		// Evita generar logs innecesarios para validaciones automáticas de dominios
		if (path.contains("/.well-known/")) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "Resource not found", LocalDateTime.now(),
				path);

		return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	/**
	 * Manejo genérico de cualquier excepción no controlada (500). Garantiza que la
	 * API nunca lanza stacktraces sin procesar.
	 */

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {

		ErrorResponse error = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"An internal error occurred: " + ex.getMessage(), LocalDateTime.now(), request.getDescription(false));

		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	/**
	 * DTO interno usado como cuerpo de respuesta estándar de errores. Utiliza
	 * record, por lo que es inmutable y más compacto.
	 */

	public record ErrorResponse(int status, String message, LocalDateTime timestamp, String path) {
	}
}
