package com.empleaconecta.controller;

import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.ContactForm;
import com.empleaconecta.service.ContactFormService;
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
 * Controlador para la gestión de formularios de contacto dentro del panel de
 * administración.
 *
 * Funcionalidades principales: 
 * 1: Listado y filtrado por estado y tipo. 
 * 2: Visualización del formulario. 
 * 3: Cambio de estado interno.
 * 4: Envío de respuesta al usuario. 
 * 5: Eliminación del formulario.
 *
 * Acceso restringido exclusivamente a administradores.
 */
@Controller
@RequestMapping("/admin/contact-forms")
@PreAuthorize("hasRole('ADMIN')")
public class AdminContactFormController {

	@Autowired
	private ContactFormService contactFormService;

	/**
	 * Muestra la lista paginada de formularios de contacto con posibilidad de filtrado.
	 */

	@GetMapping
	public String listContactForms(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String status,
			@RequestParam(required = false) String type, Model model) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<ContactForm> contactFormsPage;
		// Filtros por estado y tipo
		if (status != null && !status.isEmpty() && type != null && !type.isEmpty()) {
			contactFormsPage = contactFormService.getContactFormsByStatusAndType(status, type, pageable);
		} else if (status != null && !status.isEmpty()) {
			contactFormsPage = contactFormService.getContactFormsByStatus(status, pageable);
		} else if (type != null && !type.isEmpty()) {
			contactFormsPage = contactFormService.getContactFormsByType(type, pageable);
		} else {
			contactFormsPage = contactFormService.getAllContactForms(pageable);
		}
		// Datos para mostrar en la vista
		model.addAttribute("contactForms", contactFormsPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", contactFormsPage.getTotalPages());
		model.addAttribute("totalForms", contactFormsPage.getTotalElements());
		model.addAttribute("selectedStatus", status);
		model.addAttribute("selectedType", type);

		// Estadísticas
		model.addAttribute("totalPending", contactFormService.countByStatus("PENDING"));
		model.addAttribute("totalRead", contactFormService.countByStatus("READ"));
		model.addAttribute("totalResponded", contactFormService.countByStatus("RESPONDED"));
		model.addAttribute("totalArchived", contactFormService.countByStatus("ARCHIVED"));

		model.addAttribute("pageTitle", "Formularios de Contacto");
		return "admin/contact-forms/list";
	}

	/**
	 * Muestra los detalles de un formulario de contacto.
	 */

	@GetMapping("/{id}")
	public String viewContactForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			ContactForm contactForm = contactFormService.getContactFormById(id);
			model.addAttribute("contactForm", contactForm);
			model.addAttribute("pageTitle", "Formulario de Contacto #" + id);
			return "admin/contact-forms/view";
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El formulario de contacto no existe.");
			return "redirect:/admin/contact-forms";
		}
	}

	/**
	 * Actualiza el estado del formulario (READ, RESPONDED, ARCHIVED, etc.).
	 */
	@PostMapping("/{id}/status")
	public String updateStatus(@PathVariable Long id, @RequestParam String status,
			@RequestParam(required = false) String adminNotes, RedirectAttributes redirectAttributes) {

		try {
			contactFormService.updateContactFormStatus(id, status, adminNotes);
			redirectAttributes.addFlashAttribute("success", "Estado del formulario actualizado correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El formulario de contacto no existe.");
		} catch (BadRequestException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
		}

		return "redirect:/admin/contact-forms/" + id;
	}

	/**
	 * Envía una respuesta al usuario y actualiza el estado del formulario.
	 */

	@PostMapping("/{id}/respond")
	public String respondToContactForm(@PathVariable Long id, @RequestParam String responseMessage,
			@RequestParam(required = false) String adminNotes, RedirectAttributes redirectAttributes) {

		try {
			contactFormService.respondToContactForm(id, responseMessage, adminNotes);
			redirectAttributes.addFlashAttribute("success", "Respuesta enviada correctamente al usuario.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El formulario de contacto no existe.");
		} catch (BadRequestException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al enviar la respuesta: " + e.getMessage());
		}

		return "redirect:/admin/contact-forms/" + id;
	}

	/**
	 * Elimina un formulario de contacto del sistema.
	 */
	@PostMapping("/{id}/delete")
	public String deleteContactForm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			contactFormService.deleteContactForm(id);
			redirectAttributes.addFlashAttribute("success", "Formulario de contacto eliminado correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El formulario de contacto no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al eliminar el formulario: " + e.getMessage());
		}

		return "redirect:/admin/contact-forms";
	}
}
