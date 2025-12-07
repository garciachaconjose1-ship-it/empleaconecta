package com.empleaconecta.controller;

import com.empleaconecta.dto.OfferRequest;
import com.empleaconecta.dto.OfferResponse;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Company;
import com.empleaconecta.model.Skill;
import com.empleaconecta.model.Offer;
import com.empleaconecta.repository.ApplicationRepository;
import com.empleaconecta.repository.CompanyRepository;
import com.empleaconecta.repository.OfferRepository;
import com.empleaconecta.repository.SkillRepository;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controlador web (Thymeleaf) que gestiona toda la parte visual de ofertas.
 *
 * Ruta base: /offers
 *
 * Funcionalidades: 
 * - Listar ofertas con filtros. 
 * - Ver “Mis ofertas” para empresas. 
 * - Crear ofertas desde vista web. 
 * - Editar ofertas existentes. 
 * - Eliminar ofertas. 
 * - Ver detalles individuales. 
 * - Fragmento AJAX para refrescar listados filtrados.
 *
 */
@Controller
@RequestMapping("/offers")
public class OfferWebController {

	@Autowired
	private OfferService offerService;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private SkillRepository skillRepository;

	@Autowired
	private ApplicationRepository applicationRepository;

	@Autowired
	private OfferRepository offerRepository;

	/**
	 * Vista principal de ofertas públicas con filtros.
	 *
	 * GET /offers
	 *
	 * Soporta: 
	 * - keyword 
	 * - location 
	 * - contractType 
	 * - paginación
	 *
	 * Si hay filtros:  searchOffersWithFilters() 
	 * Si no hay filtros: getAllActiveOffers()
	 */
	@GetMapping
	public String getOffers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(required = false) String keyword, @RequestParam(required = false) String location,
			@RequestParam(required = false) String contractType, Model model) {

		Pageable pageable = PageRequest.of(page, size);

		Page<OfferResponse> offersPage;
		// Aplica filtros si se proporcionan, sino mostrar todas las ofertas
		if ((keyword != null && !keyword.trim().isEmpty()) || (location != null && !location.trim().isEmpty())
				|| (contractType != null && !contractType.trim().isEmpty())) {
			offersPage = offerService.searchOffersWithFilters(keyword, location, contractType, pageable);
		} else {
			offersPage = offerService.getAllActiveOffers(pageable);
		}

		model.addAttribute("offers", offersPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", offersPage.getTotalPages());
		model.addAttribute("totalOffers", offersPage.getTotalElements());
		model.addAttribute("keyword", keyword);
		model.addAttribute("location", location);
		model.addAttribute("contractType", contractType);
		model.addAttribute("availableLocations", offerService.getAvailableLocations());
		model.addAttribute("availableContractTypes", offerService.getAvailableContractTypes());
		model.addAttribute("newOffersToday", offerService.countNewOffersToday());
		model.addAttribute("pageTitle", "Ofertas de Empleo");

		return "offers/list";
	}

	/**
	 * Ofertas creadas por el usuario autenticado (empresa).
	 *
	 * GET /offers/my
	 *
	 * Usa OfferService.getOffersByCompanyUser() para evitar cargar empresas manualmente.
	 */
	@GetMapping("/my")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String getMyOffers(@AuthenticationPrincipal UserDetailsImpl userDetails,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {

		Pageable pageable = PageRequest.of(page, size);
		Page<OfferResponse> offersPage = offerService.getOffersByCompanyUser(userDetails.getId(), pageable);

		model.addAttribute("offers", offersPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", offersPage.getTotalPages());
		model.addAttribute("totalOffers", offersPage.getTotalElements());
		model.addAttribute("pageTitle", "Mis Ofertas");

		return "offers/my-offers";
	}

	/**
	 * Formulario para crear una oferta.
	 *
	 * GET /offers/create
	 *
	 * Requiere: 
	 * - El usuario debe tener al menos una empresa registrada.
	 */
	@GetMapping("/create")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String showCreateOfferForm(Model model, @AuthenticationPrincipal UserDetailsImpl userDetails) {
		// Obtenemos empresas del usuario
		List<Company> companies = companyRepository.findByUserId(userDetails.getId());
		if (companies.isEmpty()) {
			model.addAttribute("error", "Debes registrar tu empresa primero antes de crear ofertas.");
			model.addAttribute("showCreateCompanyLink", true);
			return "offers/list";
		}

		List<Skill> skills = skillRepository.findAll();

		model.addAttribute("offerRequest", new OfferRequest());
		model.addAttribute("companies", companies);
		model.addAttribute("skills", skills);
		model.addAttribute("pageTitle", "Crear Nueva Oferta");
		return "offers/create";
	}

	/**
	 * Procesa la creación de una oferta desde la vista web.
	 *
	 * POST /offers/create
	 */
	@PostMapping("/create")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String createOffer(OfferRequest offerRequest, @RequestParam(required = false) List<Long> skillIds,
			@AuthenticationPrincipal UserDetailsImpl userDetails, RedirectAttributes redirectAttributes) {
		try {
			// Convertimos List a Set para habilidades
			if (skillIds != null && !skillIds.isEmpty()) {
				offerRequest.setSkillIds(new HashSet<>(skillIds));
			}

			// Creamos la oferta
			OfferResponse offer = offerService.createOffer(offerRequest, userDetails.getId());
			redirectAttributes.addFlashAttribute("success", "Oferta creada exitosamente: " + offer.getTitle());
			return "redirect:/offers/" + offer.getId();
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al crear la oferta: " + e.getMessage());
			return "redirect:/offers/create";
		}
	}

	/**
	 * Vista de detalle de una oferta.
	 *
	 * GET /offers/{id}
	 *
	 * Incluye: - Información completa de la oferta. 
	 * - Verificación de si el usuario ya postuló.
	 */
	@GetMapping("/{id}")
	public String getOfferDetail(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {
		try {
			OfferResponse offer = offerService.getOfferById(id);
			model.addAttribute("offer", offer);
			model.addAttribute("pageTitle", offer.getTitle());

			// Verificar si el usuario ya postulóa esta oferta (solo si está autenticado)
			try {
				if (userDetails != null) {
					boolean hasApplied = applicationRepository.existsByUserIdAndOfferId(userDetails.getId(), id);
					model.addAttribute("hasApplied", hasApplied);
				}
			} catch (Exception e) {
				// Si hay error, simplemente no establecer el atributo
				model.addAttribute("hasApplied", false);
			}

			return "offers/detail";
		} catch (ResourceNotFoundException e) {
			model.addAttribute("error", "La oferta solicitada no existe.");
			model.addAttribute("pageTitle", "Oferta no encontrada");
			return "offers/list";
		}
	}

	/**
	 * Formulario de edición de oferta.
	 *
	 * GET /offers/{id}/edit
	 *
	 * Verifica: 
	 * - Que la oferta existe. 
	 * - Que pertenece al usuario autenticado o que es admin.
	 */
	@GetMapping("/{id}/edit")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String showEditOfferForm(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {
		try {
			Offer offer = offerRepository.findById(id)
					.orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));

			// Verificamos que la oferta pertenece al usuario
			if (!offer.getCompany().getUser().getId().equals(userDetails.getId()) && !hasAdminRole(userDetails)) {
				model.addAttribute("error", "No tienes permiso para editar esta oferta.");
				return "redirect:/offers/my";
			}

			OfferResponse offerResponse = OfferResponse.fromEntity(offer);

			// Obtenemos empresas del usuario
			List<Company> companies = companyRepository.findByUserId(userDetails.getId());
			List<Skill> skills = skillRepository.findAll();

			// Convertimos OfferResponse a OfferRequest para el formulario
			OfferRequest offerRequest = new OfferRequest();
			offerRequest.setCompanyId(offerResponse.getCompanyId());
			offerRequest.setTitle(offerResponse.getTitle());
			offerRequest.setDescription(offerResponse.getDescription());
			offerRequest.setRequirements(offerResponse.getRequirements());
			offerRequest.setResponsibilities(offerResponse.getResponsibilities());
			offerRequest.setBenefits(offerResponse.getBenefits());
			offerRequest.setSalaryMin(offerResponse.getSalaryMin());
			offerRequest.setSalaryMax(offerResponse.getSalaryMax());
			offerRequest.setSalaryCurrency(offerResponse.getSalaryCurrency());
			offerRequest.setContractType(offerResponse.getContractType());
			offerRequest.setWorkMode(offerResponse.getWorkMode());
			offerRequest.setLocation(offerResponse.getLocation());
			offerRequest.setExperienceRequired(offerResponse.getExperienceRequired());
			offerRequest.setEducationRequired(offerResponse.getEducationRequired());
			offerRequest.setStatus(offerResponse.getStatus());
			offerRequest.setVacancies(offerResponse.getVacancies());
			offerRequest.setExpiresAt(offerResponse.getExpiresAt());

			// Obtener IDs de habilidades de la oferta
			if (offer.getSkills() != null && !offer.getSkills().isEmpty()) {
				Set<Long> skillIds = offer.getSkills().stream().map(skill -> skill.getId())
						.collect(java.util.stream.Collectors.toSet());
				offerRequest.setSkillIds(skillIds);
			}

			model.addAttribute("offerRequest", offerRequest);
			model.addAttribute("offerId", id);
			model.addAttribute("companies", companies);
			model.addAttribute("skills", skills);
			model.addAttribute("pageTitle", "Editar Oferta");
			return "offers/edit";
		} catch (ResourceNotFoundException e) {
			model.addAttribute("error", "La oferta solicitada no existe.");
			return "redirect:/offers/my";
		}
	}

	/**
	 * Procesa la edición de una oferta.
	 *
	 * POST /offers/{id}/edit
	 *
	 * Permite modificar habilidades, descripción, salario, requisitos, etc.
	 */
	@PostMapping("/{id}/edit")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String updateOffer(@PathVariable Long id, OfferRequest offerRequest,
			@RequestParam(required = false) List<Long> skillIds, @AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {
		try {
			// Verifica que la oferta existe y pertenece al usuario
			Offer existingOffer = offerRepository.findById(id)
					.orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
			if (!existingOffer.getCompany().getUser().getId().equals(userDetails.getId())
					&& !hasAdminRole(userDetails)) {
				redirectAttributes.addFlashAttribute("error", "No tienes permiso para editar esta oferta.");
				return "redirect:/offers/my";
			}

			// Convierte List a Set para skillIds
			if (skillIds != null && !skillIds.isEmpty()) {
				offerRequest.setSkillIds(new HashSet<>(skillIds));
			}

			// Actualizar la oferta
			OfferResponse updatedOffer = offerService.updateOffer(id, offerRequest, userDetails.getId());
			redirectAttributes.addFlashAttribute("success",
					"Oferta actualizada exitosamente: " + updatedOffer.getTitle());
			return "redirect:/offers/" + id;
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al actualizar la oferta: " + e.getMessage());
			return "redirect:/offers/" + id + "/edit";
		}
	}

	/**
	 * Elimina una oferta.
	 *
	 * POST /offers/{id}/delete
	 *
	 * Verifica permisos antes de eliminar.
	 */
	@PostMapping("/{id}/delete")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String deleteOffer(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {
		try {
			// Verificar que la oferta existe y pertenece al usuario
			Offer existingOffer = offerRepository.findById(id)
					.orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
			if (!existingOffer.getCompany().getUser().getId().equals(userDetails.getId())
					&& !hasAdminRole(userDetails)) {
				redirectAttributes.addFlashAttribute("error", "No tienes permiso para eliminar esta oferta.");
				return "redirect:/offers/my";
			}

			// Eliminamos la oferta
			offerService.deleteOffer(id, userDetails.getId());
			redirectAttributes.addFlashAttribute("success", "Oferta eliminada exitosamente.");
			return "redirect:/offers/my";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al eliminar la oferta: " + e.getMessage());
			return "redirect:/offers/my";
		}
	}

	/**
	 * Endpoint para filtrar ofertas SIN recargar la página.
	 *
	 * GET /offers/filter
	 *
	 * Devuelve solo el fragmento Thymeleaf `offers-list`.
	 */
	@GetMapping("/filter")
	public String filterOffers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(required = false) String keyword, @RequestParam(required = false) String location,
			@RequestParam(required = false) String contractType, Model model) {

		Pageable pageable = PageRequest.of(page, size);

		// Usar filtros si alguno está presente, sino mostrar todas las ofertas
		Page<OfferResponse> offersPage;
		if ((keyword != null && !keyword.trim().isEmpty()) || (location != null && !location.trim().isEmpty())
				|| (contractType != null && !contractType.trim().isEmpty())) {
			offersPage = offerService.searchOffersWithFilters(keyword, location, contractType, pageable);
		} else {
			offersPage = offerService.getAllActiveOffers(pageable);
		}

		model.addAttribute("offers", offersPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", offersPage.getTotalPages());
		model.addAttribute("totalOffers", offersPage.getTotalElements());
		model.addAttribute("keyword", keyword);
		model.addAttribute("location", location);
		model.addAttribute("contractType", contractType);
		model.addAttribute("availableLocations", offerService.getAvailableLocations());
		model.addAttribute("availableContractTypes", offerService.getAvailableContractTypes());

		return "offers/offers-list :: offers-list";
	}

	/** Comprobamos si el usuario tiene rol ADMIN. */
	private boolean hasAdminRole(UserDetailsImpl userDetails) {
		if (userDetails == null || userDetails.getAuthorities() == null) {
			return false;
		}
		return userDetails.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}
}
