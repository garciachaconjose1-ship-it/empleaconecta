package com.empleaconecta.controller;

import com.empleaconecta.dto.MessageResponse;
import com.empleaconecta.dto.OfferRequest;
import com.empleaconecta.dto.OfferResponse;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.OfferService;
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

/**
 * Controlador REST para la gestión de ofertas de empleo.
 *
 * Ruta base: /api/offers
 *
 * Expone endpoints tipo API (JSON) para: 
 * - Consultar ofertas públicas (listado y detalle). 
 * - Buscar ofertas por palabra clave. 
 * - Consultar ofertas por empresa. 
 * - Crear, actualizar y eliminar ofertas (empresa/admin).
 *
 */
@RestController
@RequestMapping("/api/offers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OfferController {

	@Autowired
	private OfferService offerService;

	/**
	 * Devuelve un listado paginado de ofertas activas para uso público.
	 *
	 * GET /api/offers/public
	 *
	 * Parámetros: 
	 * - page: número de página (base 0). 
	 * - size: tamaño de página. 
	 * - sortBy: campo por el que se ordena (por defecto createdAt). 
	 * - sortDir: dirección de ordenación (asc/desc).
	 *
	 * Retorna: 
	 * - Page<OfferResponse> con ofertas activas.
	 */
	@GetMapping("/public")
	public ResponseEntity<Page<OfferResponse>> getAllOffers(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String sortDir) {
		// Configuración de orden: ascendente o descendente según sortDir
		Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		Pageable pageable = PageRequest.of(page, size, sort);

		Page<OfferResponse> offers = offerService.getAllActiveOffers(pageable);
		return ResponseEntity.ok(offers);
	}

	/**
	 * Busca ofertas públicas por palabra clave.
	 *
	 * GET /api/offers/public/search
	 *
	 * Parámetros: 
	 * 
	 * - keyword: texto a buscar (título, descripción, etc., según lógica del servicio). 
	 * - page, size: paginación.
	 */
	@GetMapping("/public/search")
	public ResponseEntity<Page<OfferResponse>> searchOffers(@RequestParam String keyword,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		Pageable pageable = PageRequest.of(page, size);
		Page<OfferResponse> offers = offerService.searchOffers(keyword, pageable);
		return ResponseEntity.ok(offers);
	}

	/**
	 * Devuelve el detalle de una oferta pública por su id.
	 *
	 * GET /api/offers/public/{id}
	 *
	 * Si la oferta no existe o no está activa, el servicio lanzará una excepción de
	 * tipo ResourceNotFound.
	 */
	@GetMapping("/public/{id}")
	public ResponseEntity<OfferResponse> getOfferById(@PathVariable Long id) {
		OfferResponse offer = offerService.getOfferById(id);
		return ResponseEntity.ok(offer);
	}

	/**
	 * Devuelve las ofertas de una empresa concreta.
	 *
	 * GET /api/offers/company/{companyId}
	 *
	 * Pensado para paneles de empresa o administración.
	 */
	@GetMapping("/company/{companyId}")
	public ResponseEntity<Page<OfferResponse>> getOffersByCompany(@PathVariable Long companyId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<OfferResponse> offers = offerService.getOffersByCompany(companyId, pageable);
		return ResponseEntity.ok(offers);
	}

	/**
	 * Crea una nueva oferta de empleo.
	 *
	 * POST /api/offers
	 *
	 * Solo accesible para usuarios con rol COMPANY o ADMIN.
	 *
	 * El usuario autenticado se utiliza para asociar la oferta a la empresa
	 * correspondiente (según su id).
	 */
	@PostMapping
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public ResponseEntity<OfferResponse> createOffer(@Valid @RequestBody OfferRequest request,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {
		OfferResponse offer = offerService.createOffer(request, userDetails.getId());
		return ResponseEntity.ok(offer);
	}

	/**
	 * Actualiza una oferta existente.
	 *
	 * PUT /api/offers/{id}
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 *
	 * El servicio valida que la oferta pertenece a la empresa del usuario
	 * autenticado (o que es admin).
	 */
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public ResponseEntity<OfferResponse> updateOffer(@PathVariable Long id, @Valid @RequestBody OfferRequest request,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {
		OfferResponse offer = offerService.updateOffer(id, request, userDetails.getId());
		return ResponseEntity.ok(offer);
	}

	/**
	 * Elimina una oferta.
	 *
	 * DELETE /api/offers/{id}
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 *
	 * El servicio controla permisos y consistencia.
	 */
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public ResponseEntity<MessageResponse> deleteOffer(@PathVariable Long id,
			@AuthenticationPrincipal UserDetailsImpl userDetails) {
		offerService.deleteOffer(id, userDetails.getId());
		return ResponseEntity.ok(new MessageResponse("Offer deleted successfully"));
	}
}
