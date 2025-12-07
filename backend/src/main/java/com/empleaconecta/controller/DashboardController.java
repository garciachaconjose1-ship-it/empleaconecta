package com.empleaconecta.controller;

import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

/**
 * Controlador web (Thymeleaf) para mostrar el panel principal del usuario
 * (dashboard).
 *
 * Ruta base: /dashboard
 *
 * Funcionalidades: 
 * - Mostrar el Dashboard con información básica del usuario autenticado. 
 * - Mostrar un mensaje de bienvenida solo tras el login (usando HttpSession). 
 * - Indicar si el email del usuario está pendiente de verificación.
 *
 */
@Controller
@RequestMapping("/dashboard")
public class DashboardController {

	@Autowired
	private UserRepository userRepository;

	/**
	 * Muestra la vista del Dashboard.
	 *
	 * GET /dashboard
	 *
	 * Flujo principal: 
	 * 1. Añade título de página. 
	 * 2. Si la sesión contiene
	 * loginSuccess, muestra un mensaje personalizado de bienvenida. 
	 * 3. Comprueba si el usuario está autenticado:, Obtiene información completa del usuario. 
	 * Determina el rol principal,  Comprueba si su email está verificado. 
	 * 4.Devuelve la plantilla "dashboard".
	 */

	@GetMapping
	public String dashboard(Model model, HttpSession session) {
		model.addAttribute("pageTitle", "Dashboard");

		// Verifica si viene de un login exitoso (solo mostrar mensaje una vez)
		if (session != null) {
			Boolean loginSuccess = (Boolean) session.getAttribute("loginSuccess");

			if (loginSuccess != null && loginSuccess) {
				String userFirstName = (String) session.getAttribute("userFirstName");

				if (userFirstName != null && !userFirstName.isEmpty()) {
					model.addAttribute("message", "¡Bienvenido de nuevo, " + userFirstName + "!");
				} else {
					model.addAttribute("message", "¡Bienvenido de nuevo a EmpleaConecta!");
				}

				// Elimina atributos de sesión para no repetir el mensaje
				session.removeAttribute("loginSuccess");
				session.removeAttribute("welcomeMessage");
				session.removeAttribute("userFirstName");
			}
		}

		// Obtiene información del usuario autenticado
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {

			String userEmail = authentication.getName();
			// Busca información completa del usuario en la BD
			Optional<User> userOpt = userRepository.findByEmail(userEmail);

			if (userOpt.isPresent()) {
				User user = userOpt.get();
				// Pasa información del usuario a la vista
				model.addAttribute("user", user);
				model.addAttribute("userRole", user.getRoles().iterator().next().getName());
				model.addAttribute("isAuthenticated", true);

				// Verifica si el email está verificado
				Boolean emailVerified = user.getEmailVerified();
				if (emailVerified == null || !emailVerified) {
					model.addAttribute("emailNotVerified", true);
					model.addAttribute("userEmail", user.getEmail());
				}
			}
		} else {
			// Si no está autenticado
			model.addAttribute("isAuthenticated", false);
		}

		return "dashboard";
	}

	/**
	 * Maneja envíos POST al Dashboard.
	 *
	 * POST /dashboard
	 *
	 */
	@PostMapping
	public String dashboardPost(Model model) {
		model.addAttribute("pageTitle", "Dashboard");
		return "redirect:/dashboard";
	}
}