package com.empleaconecta.controller;

import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Offer;
import com.empleaconecta.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador del panel de administración para la moderación de ofertas.
 *
 * Funcionalidades principales: 
 * 1: Listar todas las ofertas con filtros (estado, palabra clave). 
 * 2: Visualizar una oferta para moderación. 
 * 3: Aprobar o rechazar ofertas. 
 * 4: Actualizar estado general de una oferta. 
 * 5: Eliminar ofertas.
 *
 * Acceso exclusivo para usuarios con rol ADMIN.
 */
@Controller
@RequestMapping("/admin/offers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOfferController {

	@Autowired
	private OfferService offerService;

	/**
	 * Lista paginada de ofertas con filtros opcionales por estado o palabra clave.
	 */
	@GetMapping
	public String listOffers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String status, @RequestParam(required = false) String keyword,
			Model model) {

		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<Offer> offersPage;
		// Filtros
		if (keyword != null && !keyword.trim().isEmpty()) {
			// Búsqueda por palabra clave
			offersPage = offerService.searchAllOffers(keyword, status, pageable);
		} else if (status != null && !status.trim().isEmpty()) {
			// Filtrar por estado
			offersPage = offerService.getOffersByStatus(status, pageable);
		} else {
			// Todas las ofertas
			offersPage = offerService.getAllOffers(pageable);
		}
		// Datos para la vista
		model.addAttribute("offers", offersPage.getContent());
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", offersPage.getTotalPages());
		model.addAttribute("totalOffers", offersPage.getTotalElements());
		model.addAttribute("status", status);
		model.addAttribute("keyword", keyword);
		model.addAttribute("pageTitle", "Moderación de Ofertas");

		return "admin/offers/list";
	}

	/**
	 * Muestra una oferta específica para su revisión o moderación.
	 */
	@GetMapping("/{id}")
	public String viewOffer(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			Offer offer = offerService.getOfferEntityById(id);
			model.addAttribute("offer", offer);
			model.addAttribute("pageTitle", "Moderar Oferta");
			return "admin/offers/moderate";
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta no existe.");
			return "redirect:/admin/offers";
		}
	}

	/**
	 * Aprueba una oferta, marcándola como publicada.
	 */
	@PostMapping("/{id}/approve")
	public String approveOffer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			offerService.updateOfferStatus(id, "PUBLISHED");
			redirectAttributes.addFlashAttribute("success", "Oferta aprobada y publicada correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al aprobar la oferta: " + e.getMessage());
		}
		return "redirect:/admin/offers/" + id;
	}

	/**
	 * Rechaza una oferta. Opcionalmente puede incluirse un motivo.
	 */
	@PostMapping("/{id}/reject")
	public String rejectOffer(@PathVariable Long id, @RequestParam(required = false) String reason,
			RedirectAttributes redirectAttributes) {
		try {
			offerService.updateOfferStatus(id, "REJECTED");
			// Aquí podrías agregar lógica para guardar el motivo del rechazo
			redirectAttributes.addFlashAttribute("success", "Oferta rechazada correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al rechazar la oferta: " + e.getMessage());
		}
		return "redirect:/admin/offers/" + id;
	}

	/**
	 * Actualiza cualquier estado válido de una oferta
	 */
	@PostMapping("/{id}/status")
	public String updateStatus(@PathVariable Long id, @RequestParam String status,
			RedirectAttributes redirectAttributes) {
		try {
			offerService.updateOfferStatus(id, status);
			redirectAttributes.addFlashAttribute("success", "Estado de la oferta actualizado correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
		}
		return "redirect:/admin/offers/" + id;
	}

	/**
	 * Elimina una oferta del sistema.
	 */
	@PostMapping("/{id}/delete")
	public String deleteOffer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			offerService.deleteOffer(id);
			redirectAttributes.addFlashAttribute("success", "Oferta eliminada correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "La oferta no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al eliminar la oferta: " + e.getMessage());
		}
		return "redirect:/admin/offers";
	}
}
