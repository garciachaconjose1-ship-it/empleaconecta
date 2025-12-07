package com.empleaconecta.controller;

import com.empleaconecta.dto.ContactFormRequest;
import com.empleaconecta.service.ContactFormService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.security.UserDetailsImpl;

import java.util.Optional;

/**
 * Controlador web (Thymeleaf) para la gestión del formulario de contacto.
 *
 * Ruta base: /contact
 *
 * Funcionalidades: 
 * - Mostrar formulario de contacto. 
 * - Pre-rellenar datos si el usuario está autenticado (nombre, email, tipo). 
 * - Procesar el envío del formulario, guardar los datos y enviar notificación.
 */
@Controller
@RequestMapping("/contact")
public class ContactFormController {

	@Autowired
	private ContactFormService contactFormService;

	@Autowired
	private UserRepository userRepository;

	/**
	 * Muestra el formulario de contacto.
	 *
	 * GET /contact
	 *
	 * Si el usuario está autenticado, se rellenan automáticamente algunos campos: -
	 * name - email - type (CANDIDATE / COMPANY / ANONYMOUS)
	 *
	 * Se inicializa el objeto ContactFormRequest para el formulario.
	 */
	@GetMapping
	public String showContactForm(Model model) {
		model.addAttribute("pageTitle", "Contacto");
		model.addAttribute("contactFormRequest", new ContactFormRequest());

		// Recuperar autenticación actual
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {
			// Si hay un usuario autenticado (y no es anonymousUser), se precargan datos
			if (authentication.getPrincipal() instanceof UserDetailsImpl) {
				UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
				Optional<com.empleaconecta.model.User> userOpt = userRepository.findById(userDetails.getId());

				if (userOpt.isPresent()) {
					com.empleaconecta.model.User user = userOpt.get();
					ContactFormRequest request = new ContactFormRequest();
					request.setName(user.getFirstName() + " " + user.getLastName());
					request.setEmail(user.getEmail());

					// Determina tipo según el rol
					String userRole = user.getRoles().iterator().next().getName();
					if (userRole.equals("ROLE_CANDIDATE")) {
						request.setType("CANDIDATE");
					} else if (userRole.equals("ROLE_COMPANY")) {
						request.setType("COMPANY");
					} else {
						request.setType("ANONYMOUS");
					}

					model.addAttribute("contactFormRequest", request);
				}
			}
		}

		return "contact/form";
	}

	/**
	 * Procesa el formulario de contacto.
	 *
	 * POST /contact
	 *
	 * Usa validación con @Valid y BindingResult.
	 *
	 * Flujo: 
	 * - Si hay errores de validación, se vuelve a mostrar el formulario. 
	 * - Si es correcto: 
	 *  1- Obtiene userId si el usuario está autenticado.
	 *  2- Llama a ContactFormService.submitContactForm() .
	 *  3- Muestra un mensaje de éxito con FlashAttributes.
	 */

	@PostMapping
	public String submitContactForm(@Valid ContactFormRequest contactFormRequest, BindingResult bindingResult,
			Model model, RedirectAttributes redirectAttributes) {
		// Validación del formulario
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Contacto");
			return "contact/form";
		}

		try {
			// Obtener ID de usuario si está autenticado
			Long userId = null;
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			if (authentication != null && authentication.isAuthenticated()
					&& !authentication.getName().equals("anonymousUser")) {

				if (authentication.getPrincipal() instanceof UserDetailsImpl) {
					UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
					userId = userDetails.getId();
				}
			}
			// Procesa el formulario en servicio (almacenar o enviar email)
			contactFormService.submitContactForm(contactFormRequest, userId);
			// Mensaje de éxito
			redirectAttributes.addFlashAttribute("success",
					"¡Gracias por contactarnos! Hemos recibido tu mensaje y te responderemos pronto.");
			return "redirect:/contact?success=true";

		} catch (Exception e) {
			model.addAttribute("error", "Error al enviar el formulario: " + e.getMessage());
			model.addAttribute("pageTitle", "Contacto");
			return "contact/form";
		}
	}
}
