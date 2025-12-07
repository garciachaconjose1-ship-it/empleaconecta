package com.empleaconecta.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

/**
 * Manejador global de excepciones orientado exclusivamente a controladores que
 * devuelven vistas (Thymeleaf). Se ejecuta con mayor prioridad que
 * GlobalExceptionHandler debido a la anotación @Order(1).
 *
 * Intercepta errores de subida de archivos que exceden el tamaño permitido,
 * permitiendo personalizar tanto el mensaje como la vista o redirección según
 * la ruta donde se produjo la subida.
 */
@ControllerAdvice
@Order(1) // Prioridad superior a RestControllerAdvice (API)
public class WebExceptionHandler {

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ModelAndView handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex,
			HttpServletRequest request, HttpServletResponse response) {

		String path = request.getRequestURI();
		String errorMessage = "El archivo es demasiado grande.";

		if (path.contains("/profile/candidate/upload-cv")) {
			errorMessage = "El archivo es demasiado grande. El tamaño máximo permitido es de 10MB.";
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			ModelAndView modelAndView = new ModelAndView("redirect:/profile/candidate");
			// Nos aseguramos de que exista una sesión para almacenar el mensaje
			if (request.getSession(false) == null) {
				request.getSession(true);
			}
			request.getSession().setAttribute("error", errorMessage);
			return modelAndView;

		} else if (path.contains("/companies") && path.contains("video")) {
			errorMessage = "El video supera el tamaño máximo permitido (200MB).";
			response.setStatus(HttpStatus.BAD_REQUEST.value());
			// Extrae el ID de la empresa de la ruta
			String companyId = extractCompanyIdFromPath(path);
			ModelAndView modelAndView;
			if (companyId != null) {
				modelAndView = new ModelAndView("redirect:/companies/" + companyId + "/manage-video");
			} else {
				modelAndView = new ModelAndView("redirect:/companies/my");
			}
			if (request.getSession(false) == null) {
				request.getSession(true);
			}
			request.getSession().setAttribute("error", errorMessage);
			return modelAndView;
		} else if (path.contains("/offers") && path.contains("video")) {
			errorMessage = "El video supera el tamaño máximo permitido (200MB).";
		} else if (path.contains("/api/offers") && path.contains("video")) {
			errorMessage = "El video supera el tamaño máximo permitido (200MB).";
		}
		ModelAndView modelAndView = new ModelAndView("error");
		modelAndView.addObject("error", errorMessage);
		modelAndView.addObject("status", HttpStatus.PAYLOAD_TOO_LARGE.value());
		response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
		return modelAndView;
	}

	private String extractCompanyIdFromPath(String path) {
		String[] parts = path.split("/");
		for (int i = 0; i < parts.length; i++) {
			if ("companies".equals(parts[i]) && i + 1 < parts.length) {
				try {
					Long.parseLong(parts[i + 1]); // Valida que sea numérico
					return parts[i + 1];
				} catch (NumberFormatException e) {

				}
			}
		}
		return null;
	}
}
