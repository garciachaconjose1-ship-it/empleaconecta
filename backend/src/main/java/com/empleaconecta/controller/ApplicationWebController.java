package com.empleaconecta.controller;

import com.empleaconecta.dto.ApplicationRequest;
import com.empleaconecta.dto.OfferResponse;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Application;
import com.empleaconecta.model.CandidateProfile;
import com.empleaconecta.model.Offer;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.ApplicationRepository;
import com.empleaconecta.repository.CandidateProfileRepository;
import com.empleaconecta.repository.OfferRepository;
import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.ApplicationService;
import com.empleaconecta.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controlador web (Thymeleaf) para gestionar la aplicación a ofertas desde la
 * vista de ofertas.
 *
 * Ruta base: /offers
 *
 * Funcionalidades: 
 * - Mostrar el formulario para postular a una oferta. 
 * - Procesar la aplicación a una oferta por parte de un candidato.
 */
@Controller
@RequestMapping("/offers")
public class ApplicationWebController {

	@Autowired
	private OfferService offerService;

	@Autowired
	private ApplicationService applicationService;

	@Autowired
	private ApplicationRepository applicationRepository;

	@Autowired
	private CandidateProfileRepository candidateProfileRepository;

	/**
	 * Muestra el formulario para que un candidato postule a una oferta concreta.
	 *
	 * GET /offers/{offerId}/apply
	 *
	 * Requisitos: 
	 * - El usuario debe tener rol CANDIDATE. 
	 * - La oferta debe existir.
	 * - El usuario no debe haber postulado ya a esa oferta.
	 *
	 * Si algo falla, se redirige a la vista de la oferta con un mensaje de error.
	 */
	@GetMapping("/{offerId}/apply")
	@PreAuthorize("hasRole('CANDIDATE')")
	public String showApplyForm(@org.springframework.web.bind.annotation.PathVariable Long offerId,
			@AuthenticationPrincipal UserDetailsImpl userDetails, Model model, RedirectAttributes redirectAttributes) {
		// Verificamos que la oferta existe (lanza ResourceNotFoundException si no
		// existe)
		try {
			// Verificamos que el usuario no ha postulado ya a esta oferta
			OfferResponse offer = offerService.getOfferById(offerId);

			// Verificamos que el usuario no ha postulado ya
			if (applicationRepository.existsByUserIdAndOfferId(userDetails.getId(), offerId)) {
				redirectAttributes.addFlashAttribute("error", "Ya has postulado a esta oferta.");
				return "redirect:/offers/" + offerId;
			}

			// Obtener perfil del candidato (si existe)
			Optional<CandidateProfile> candidateProfile = candidateProfileRepository.findByUserId(userDetails.getId());
			// Datos necesarios para la vista
			model.addAttribute("offer", offer);
			model.addAttribute("candidateProfile", candidateProfile.orElse(null));
			model.addAttribute("applicationRequest", new ApplicationRequest());
			model.addAttribute("pageTitle", "Aplicar a: " + offer.getTitle());
			// Vista del formulario de postulación
			return "applications/apply";

		} catch (ResourceNotFoundException e) {
			// Si la oferta no existe, volvemos al listado de ofertas
			redirectAttributes.addFlashAttribute("error", "La oferta solicitada no existe.");
			return "redirect:/offers";
		}
	}

	/**
	 * Procesa el envío del formulario de aplicación a una oferta.
	 *
	 * POST /offers/{offerId}/apply
	 *
	 * Requisitos:
	 * - El usuario debe tener rol CANDIDATE. 
	 * - La oferta debe existir.
	 * - El usuario no debe haber postulado ya.
	 *
	 * Lógica adicional: 
	 * - Si no se envía un CV (cvUrl), se intenta recuperar el CV del perfil del candidato. 
	 * - Se construye un ApplicationRequest y se delega en ApplicationService.
	 */
	@PostMapping("/{offerId}/apply")
	@PreAuthorize("hasRole('CANDIDATE')")
	public String applyToOffer(@org.springframework.web.bind.annotation.PathVariable Long offerId,
			@RequestParam(required = false) String coverLetter, @RequestParam(required = false) String cvUrl,
			@AuthenticationPrincipal UserDetailsImpl userDetails, RedirectAttributes redirectAttributes) {

		try {
			// Verifica que la oferta existe
			offerService.getOfferById(offerId);

			// Verifica que el usuario no ha postulado ya
			if (applicationRepository.existsByUserIdAndOfferId(userDetails.getId(), offerId)) {
				redirectAttributes.addFlashAttribute("error", "Ya has postulado a esta oferta.");
				return "redirect:/offers/" + offerId;
			}

			// Si no hay CV URL y el candidato tiene perfil con CV, usar ese
			if ((cvUrl == null || cvUrl.trim().isEmpty())) {
				Optional<CandidateProfile> candidateProfile = candidateProfileRepository
						.findByUserId(userDetails.getId());
				if (candidateProfile.isPresent() && candidateProfile.get().getCvUrl() != null
						&& !candidateProfile.get().getCvUrl().trim().isEmpty()) {
					cvUrl = candidateProfile.get().getCvUrl();
				}
			}

			// Crea la solicitud de aplicación
			ApplicationRequest applicationRequest = new ApplicationRequest();
			applicationRequest.setOfferId(offerId);
			applicationRequest.setCoverLetter(coverLetter);
			applicationRequest.setCvUrl(cvUrl);

			// Postulamos la oferta
			applicationService.applyToOffer(applicationRequest, userDetails.getId());

			redirectAttributes.addFlashAttribute("success",
					"¡Postulación enviada exitosamente! La empresa revisará tu perfil.");
			return "redirect:/offers/" + offerId;

		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta solicitada no existe.");
			return "redirect:/offers";
		} catch (BadRequestException e) {
			// Errores de validación de negocio (por ejemplo, falta de datos obligatorios)
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/offers/" + offerId + "/apply";
		} catch (Exception e) {
			// Cualquier otro error inesperado
			redirectAttributes.addFlashAttribute("error", "Error al enviar la postulación: " + e.getMessage());
			return "redirect:/offers/" + offerId + "/apply";
		}
	}
}

/**
 * Controlador web (Thymeleaf) para gestionar las candidaturas (applications)
 * desde el punto de vista del candidato y de la empresa.
 *
 * Ruta base: /applications
 *
 * Funcionalidades: 
 * - Listar candidaturas del candidato logado. 
 * - Listar candidaturas recibidas por la empresa. 
 * - Actualizar el estado de una candidatura. 
 * - Ver el perfil de un candidato que ha postulado.
 */

@Controller
@RequestMapping("/applications")
class MyApplicationsController {

	@Autowired
	private ApplicationService applicationService;

	@Autowired
	private OfferService offerService;

	@Autowired
	private ApplicationRepository applicationRepository;

	@Autowired
	private OfferRepository offerRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CandidateProfileRepository candidateProfileRepository;

	/**
	 * Muestra las candidaturas del candidato autenticado.
	 *
	 * GET /applications/my
	 *
	 * Solo accesible para rol CANDIDATE.
	 *
	 * Devuelve una vista con la lista paginada de postulaciones.
	 */

	@GetMapping("/my")
	@PreAuthorize("hasRole('CANDIDATE')")
	public String getMyApplications(@AuthenticationPrincipal UserDetailsImpl userDetails,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
		// Paginación ordenada por fecha de postulación más reciente
		Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
		Page<Application> applicationsPage = applicationService.getMyApplications(userDetails.getId(), pageable);
		// Datos para la vista Thymeleaf
		model.addAttribute("applications", applicationsPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", applicationsPage.getTotalPages());
		model.addAttribute("totalApplications", applicationsPage.getTotalElements());
		model.addAttribute("pageTitle", "Mis Aplicaciones");

		return "applications/my-applications";
	}

	/**
	 * Muestra las candidaturas recibidas por una empresa (o admin).
	 *
	 * GET /applications/received
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 *
	 * Permite: 
	 * - Ver todas las candidaturas a ofertas de la empresa. 
	 * - Filtrar por una oferta concreta usando el parámetro offerId.
	 */
	@GetMapping("/received")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String getReceivedApplications(@AuthenticationPrincipal UserDetailsImpl userDetails,
			@RequestParam(required = false) Long offerId, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, Model model) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
		Page<Application> applicationsPage;

		if (offerId != null) {
			// Verifica que la oferta pertenece a la empresa del usuario
			try {
				Offer offerEntity = offerRepository.findById(offerId)
						.orElseThrow(() -> new ResourceNotFoundException("Offer", "id", offerId));
				// Comprueba que la oferta pertenece a esta empresa (usuario actual)
				if (!offerEntity.getCompany().getUser().getId().equals(userDetails.getId())) {
					model.addAttribute("error", "No tienes permiso para ver las postulaciones de esta oferta.");
					applicationsPage = applicationService.getApplicationsByCompanyUser(userDetails.getId(), pageable);
				} else {
					com.empleaconecta.dto.OfferResponse offer = offerService.getOfferById(offerId);
					applicationsPage = applicationService.getApplicationsByOffer(offerId, pageable);
					model.addAttribute("selectedOffer", offer);
				}
			} catch (ResourceNotFoundException e) {
				// Si la oferta no existe, mostramos todas las postulaciones de la empresa
				model.addAttribute("error", "La oferta solicitada no existe.");
				applicationsPage = applicationService.getApplicationsByCompanyUser(userDetails.getId(), pageable);
			}
		} else {
			applicationsPage = applicationService.getApplicationsByCompanyUser(userDetails.getId(), pageable);
		}
		// Atributos para la vista
		model.addAttribute("applications", applicationsPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", applicationsPage.getTotalPages());
		model.addAttribute("totalApplications", applicationsPage.getTotalElements());
		model.addAttribute("totalAllApplications",
				applicationService.countApplicationsByCompanyUser(userDetails.getId()));
		model.addAttribute("offerId", offerId);
		model.addAttribute("pageTitle", "Aplicaciones Recibidas");

		return "applications/received-applications";
	}

	/**
	 * Actualiza el estado de una candidatura desde la interfaz web de
	 * empresa/admin.
	 *
	 * POST /applications/{id}/status
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 *
	 * Usa mensajes flash para informar del resultado de la operación.
	 */

	@PostMapping("/{id}/status")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String updateApplicationStatus(@PathVariable Long id, @RequestParam String status,
			@AuthenticationPrincipal UserDetailsImpl userDetails, RedirectAttributes redirectAttributes) {

		try {
			// Delegamos la lógica de validación y actualización al servicio
			applicationService.updateApplicationStatus(id, status, userDetails.getId());
			redirectAttributes.addFlashAttribute("success", "Estado de la postulación actualizado correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La postulación no existe.");
		} catch (BadRequestException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
		}

		return "redirect:/applications/received";
	}

	/**
	 * Muestra el perfil de un candidato que ha postulado a alguna oferta.
	 *
	 * GET /applications/candidate/{userId}/profile
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 *
	 * Validaciones: 
	 * - Que el usuario exista. 
	 * - Que el usuario tenga rol CANDIDATE.
	 * - (Opcional) Si se pasa offerId, que la postulación pertenezca a una oferta
	 * de la empresa autenticada.
	 */
	@GetMapping("/candidate/{userId}/profile")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String viewCandidateProfile(@PathVariable Long userId, @AuthenticationPrincipal UserDetailsImpl userDetails,
			@RequestParam(required = false) Long offerId, Model model, RedirectAttributes redirectAttributes) {

		try {
			// Verifica que el usuario existe y es un candidato
			User candidate = userRepository.findById(userId)
					.orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

			// Verifica que el usuario es un candidato
			boolean isCandidate = candidate.getRoles().stream()
					.anyMatch(role -> role.getName().equals("ROLE_CANDIDATE"));

			if (!isCandidate) {
				redirectAttributes.addFlashAttribute("error", "El usuario no es un candidato.");
				return "redirect:/applications/received" + (offerId != null ? "?offerId=" + offerId : "");
			}

			// Verifica que hay una postulación de este candidato a una oferta de la empresa
			if (offerId != null) {
				Optional<Application> applicationOpt = applicationRepository.findByUserIdAndOfferId(userId, offerId);
				if (applicationOpt.isPresent()) {
					Application app = applicationOpt.get();
					// Verifica que la oferta pertenece a la empresa del usuario autenticado
					if (!app.getOffer().getCompany().getUser().getId().equals(userDetails.getId())) {
						redirectAttributes.addFlashAttribute("error", "No tienes permiso para ver este perfil.");
						return "redirect:/applications/received";
					}
				}
			}

			// Obtiene el perfil del candidato
			Optional<CandidateProfile> profileOpt = candidateProfileRepository.findByUserId(userId);
			// Pasa datos a la vista
			model.addAttribute("candidate", candidate);
			model.addAttribute("profile", profileOpt.orElse(null));
			model.addAttribute("hasProfile", profileOpt.isPresent());
			model.addAttribute("pageTitle", "Perfil de " + candidate.getFullName());
			model.addAttribute("offerId", offerId);

			return "applications/candidate-profile";

		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El candidato no existe.");
			return "redirect:/applications/received" + (offerId != null ? "?offerId=" + offerId : "");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al cargar el perfil: " + e.getMessage());
			return "redirect:/applications/received" + (offerId != null ? "?offerId=" + offerId : "");
		}
	}
}
