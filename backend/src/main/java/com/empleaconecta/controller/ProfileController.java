package com.empleaconecta.controller;

import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

/**
 * Controlador web encargado de mostrar el perfil básico del usuario
 * autenticado.
 *
 * Ruta base: /profile
 *
 * Funciones principales: 
 * - Obtener los datos del usuario actualmente autenticado. 
 * - Mostrar la vista del perfil si existe. 
 * - Redirigir al login si el usuario no está autenticado.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

	@Autowired
	private UserRepository userRepository;

	/**
	 * Muestra la página del perfil del usuario.
	 *
	 * GET /profile
	 *
	 * Detalles de funcionamiento: 
	 * - Recupera la autenticación desde SecurityContext. 
	 * - Verifica si hay un usuario en sesión y si el correo coincide con uno registrado. 
	 * - Carga la información del usuario en el modelo para mostrarla en la vista. 
	 * - Indica si el email está verificado para mostrar avisos o badges en la UI. 
	 * - Si no hay usuario autenticado, redirige al login.
	 */
	@GetMapping
	public String profile(Model model) {
		model.addAttribute("pageTitle", "Mi Perfil");

		// Obtiene información del usuario autenticado
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {

			String userEmail = authentication.getName();
			Optional<User> userOpt = userRepository.findByEmail(userEmail);

			if (userOpt.isPresent()) {
				User user = userOpt.get();
				model.addAttribute("user", user);
				model.addAttribute("isAuthenticated", true);

				// Agrega estado de verificación de email
				Boolean emailVerified = user.getEmailVerified();
				model.addAttribute("emailVerified", emailVerified != null && emailVerified);
			} else {
				return "redirect:/auth/login";
			}
		} else {
			return "redirect:/auth/login";
		}

		return "profile/view";
	}
}
