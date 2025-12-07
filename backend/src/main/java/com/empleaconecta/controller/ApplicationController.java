package com.empleaconecta.controller;

import com.empleaconecta.dto.ApplicationRequest;
import com.empleaconecta.model.Application;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST para la gestión de candidaturas (Application).
 *
 * Ruta base: /api/applications
 *
 * Expone endpoints para: 
 * - Consultar las candidaturas del candidato autenticado. 
 * - Consultar candidaturas asociadas a una oferta (empresa o admin). 
 * - Aplicar a una oferta como candidato (postular). 
 * - Actualizar el estado de una candidatura.
 *
 * Todos los métodos devuelven ResponseEntity y trabajan con paginación donde corresponde.
 */
@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApplicationController {

	@Autowired
	private ApplicationService applicationService;

	/**
	 * Devuelve la lista paginada de candidaturas del candidato autenticado.
	 *
	 * Solo accesible para usuarios con rol CANDIDATE.
	 *
	 * GET /api/applications/my-applications
	 *
	 * @param userDetails datos del usuario autenticado (extraído del contexto de
	 *                    seguridad).
	 * @param page        número de página.
	 * @param size        tamaño de la página (número de registros por página).
	 * @return ResponseEntity con la página de objetos Application.
	 */

	@GetMapping("/my-applications")
	@PreAuthorize("hasRole('CANDIDATE')")
	public ResponseEntity<Page<Application>> getMyApplications(@AuthenticationPrincipal UserDetailsImpl userDetails,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		// Configuramos paginación, ordenando por fecha de candidatura (appliedAt)
		// descendente
		Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
		// Obtenemos las candidaturas del candidato autenticado
		Page<Application> applications = applicationService.getMyApplications(userDetails.getId(), pageable);
		return ResponseEntity.ok(applications);
	}

	/**
	 * Devuelve la lista paginada de candidaturas asociadas a una oferta específica.
	 *
	 * Solo accesible para usuarios con rol COMPANY o ADMIN. (La lógica interna
	 * puede validar que la empresa sea la propietaria de la oferta).
	 *
	 * GET /api/applications/offer/{offerId}
	 *
	 * @param offerId id de la oferta.
	 * @param page    número de página (base 0).
	 * @param size    tamaño de página.
	 * @return ResponseEntity con la página de Application.
	 */

	@GetMapping("/offer/{offerId}")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public ResponseEntity<Page<Application>> getApplicationsByOffer(@PathVariable Long offerId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		// Paginación, ordenando por fecha de candidatura más reciente
		Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
		// Obtenemos las candidaturas asociadas a la oferta indicada
		Page<Application> applications = applicationService.getApplicationsByOffer(offerId, pageable);
		return ResponseEntity.ok(applications);
	}

	/**
	 * Permite a un candidato postular a una oferta.
	 *
	 * Solo accesible para usuarios con rol CANDIDATE. El cuerpo de la petición
	 * contiene un ApplicationRequest con los datos necesarios (por ejemplo: id de
	 * la oferta, mensaje, etc.).
	 *
	 * @param request     DTO con los datos de la candidatura (validados
	 *                    con @Valid).
	 * @param userDetails datos del usuario autenticado (candidato).
	 * @return ResponseEntity con la Application creada.
	 */

	@PostMapping("/apply")
	@PreAuthorize("hasRole('CANDIDATE')")
	public ResponseEntity<Application> applyToOffer(@Valid @RequestBody ApplicationRequest request,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {
		// Delegamos la lógica de alta de candidatura en el servicio de aplicaciones
		Application application = applicationService.applyToOffer(request, userDetails.getId());
		// Devolvemos la candidatura creada
		return ResponseEntity.ok(application);
	}

	/**
	 * Actualiza el estado de una candidatura
	 *
	 * Solo accesible para usuarios con rol COMPANY o ADMIN. El cuerpo de la
	 * petición debe incluir un JSON con la clave "status".
	 *
	 * @param id          id de la candidatura a actualizar.
	 * @param request     mapa con el nuevo estado (status).
	 * @param userDetails datos del usuario autenticado (empresa o admin).
	 * @return ResponseEntity con la Application actualizada.
	 */

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public ResponseEntity<Application> updateApplicationStatus(@PathVariable Long id,
			@RequestBody Map<String, String> request, @AuthenticationPrincipal UserDetailsImpl userDetails) {
		// Extraemos el nuevo estado enviado desde el frontend
		String status = request.get("status");
		// Delegamos la actualización de estado en el servicio
		// (donde se pueden validar permisos, estados válidos, etc.)
		Application application = applicationService.updateApplicationStatus(id, status, userDetails.getId());
		return ResponseEntity.ok(application);
	}
}
