package com.empleaconecta.controller;

import com.empleaconecta.dto.RegisterRequest;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.service.AuthService;
import com.empleaconecta.service.EmailVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;

/**
 * Controlador web (Thymeleaf) para la gestión de autenticación: login, registro
 * y verificación de email. Este controlador trabaja con vistas (plantillas
 * HTML) y no con JSON, a diferencia de AuthController (/api/auth).
 */
@Controller
@RequestMapping("/auth")
public class AuthWebController {

	@Autowired
	private AuthService authService;

	@Autowired
	private EmailVerificationService emailVerificationService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserDetailsService userDetailsService;

	/**
	 * Muestra la página de inicio de sesión.
	 *
	 * GET /auth/login
	 *
	 * Si Spring Security redirige aquí con el parámetro ?error, se muestra un
	 * mensaje de error genérico de credenciales incorrectas.
	 */
	@GetMapping("/login")
	public String login(@RequestParam(value = "error", required = false) String error, Model model) {
		if (error != null) {
			model.addAttribute("error", "Email o contraseña incorrectos");
		}
		model.addAttribute("pageTitle", "Iniciar Sesión");
		return "auth/login";
	}

	/**
	 * Maneja el POST a /auth/login.
	 *
	 * Realmente la autenticación la gestiona Spring Security internamente, así que
	 * este método solo redirige al GET /auth/login en caso de que se acceda
	 * directamente por POST.
	 */
	@PostMapping("/login")
	public String postLogin(Model model) {
		// Este método maneja las redirecciones POST a /auth/login
		// Redirigimos a GET para mostrar la página de login
		return "redirect:/auth/login";
	}

	/**
	 * Muestra el formulario de registro.
	 *
	 * GET /auth/register
	 */
	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("pageTitle", "Registrarse");
		return "auth/register";
	}

	/**
	 * Procesa el registro de un nuevo usuario desde el formulario web.
	 *
	 * POST /auth/register
	 *
	 * Flujo: 
	 * 1. Construye un RegisterRequest a partir de los campos del formulario.
	 * 2. Llama a AuthService.register() para crear el usuario. 
	 * 3. Autentica automáticamente al usuario recién registrado. 
	 * 4. Redirige a una página que indica que debe verificar su email.
	 *
	 * En caso de error, recarga el formulario con los datos introducidos y el
	 * mensaje de error.
	 */
	@PostMapping("/register")
	public String processRegister(@RequestParam String email, @RequestParam String password,
			@RequestParam String firstName, @RequestParam String lastName, @RequestParam String userType,
			@RequestParam(required = false) String phone, HttpServletRequest request, HttpServletResponse response,
			Model model) {

		try {
			// Crea el objeto RegisterRequest
			RegisterRequest registerRequest = new RegisterRequest();
			registerRequest.setEmail(email);
			registerRequest.setPassword(password);
			registerRequest.setFirstName(firstName);
			registerRequest.setLastName(lastName);
			registerRequest.setRole(userType); // userType del formulario se mapea al campo role del DTO
			registerRequest.setPhone(phone);

			// Usar el AuthService para registrar el usuario
			authService.register(registerRequest);

			// Autentica automáticamente al usuario después del registro
			UserDetails userDetails = userDetailsService.loadUserByUsername(email);
			UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails,
					null, userDetails.getAuthorities());
			// Asocia detalles de la petición (IP, sesión…) a la autenticación
			authentication.setDetails(new WebAuthenticationDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authentication);

			// Redirige a la página que indica que es obligatorio verificar el email
			return "redirect:/auth/verify-email-required";
		} catch (Exception e) {
			// En caso de error (email duplicado, validaciones, etc.),
			// se vuelve al formulario con los datos rellenados y el mensaje de error.
			model.addAttribute("error", e.getMessage());
			model.addAttribute("email", email);
			model.addAttribute("firstName", firstName);
			model.addAttribute("lastName", lastName);
			model.addAttribute("userType", userType);
			model.addAttribute("phone", phone);
			return "auth/register";
		}
	}

	/**
	 * Muestra una página amigable tras el logout.
	 *
	 * GET /auth/logout-success
	 *
	 */
	@GetMapping("/logout-success")
	public String logoutSuccess(Model model) {
		model.addAttribute("pageTitle", "Sesión Cerrada");
		model.addAttribute("successMessage", "Has cerrado sesión correctamente. ¡Hasta pronto!");
		return "auth/logout-success";
	}

	/**
	 * Procesa el enlace de verificación de email que llega por correo.
	 *
	 * Usa EmailVerificationService para validar el token: 
	 * - Si es válido, marca el email como verificado. 
	 * - Si no lo es o ha caducado, muestra mensaje de error.
	 */
	@GetMapping("/verify-email")
	public String verifyEmail(@RequestParam("token") String token, Model model) {
		model.addAttribute("pageTitle", "Verificación de Email");

		boolean verified = emailVerificationService.verifyToken(token);

		if (verified) {
			model.addAttribute("success", true);
			model.addAttribute("message", "¡Tu correo electrónico ha sido verificado exitosamente!");
		} else {
			model.addAttribute("success", false);
			model.addAttribute("message",
					"El enlace de verificación no es válido o ha expirado. Por favor, solicita un nuevo enlace.");
		}

		return "auth/verify-email";
	}

	/**
	 * Maneja la petición para reenviar el email de verificación.
	 * 
	 * El usuario introduce su email y se intenta enviar de nuevo el enlace.
	 */

	@PostMapping("/resend-verification")
	public String resendVerification(@RequestParam("email") String email, Model model) {
		model.addAttribute("pageTitle", "Reenviar Verificación");

		boolean sent = emailVerificationService.resendVerificationEmail(email);

		if (sent) {
			model.addAttribute("success", true);
			model.addAttribute("message", "Se ha enviado un nuevo enlace de verificación a tu correo electrónico.");
		} else {
			model.addAttribute("success", false);
			model.addAttribute("message",
					"No se pudo enviar el email de verificación. Verifica que el correo sea correcto o que no esté ya verificado.");
		}

		return "auth/resend-verification";
	}

	/**
	 * Muestra una página indicando que la verificación de email es obligatoria.
	 * 
	 * Obtiene el usuario autenticado desde el SecurityContext y muestra: 
	 * - Email del usuario 
	 * - Nombre (si está disponible)
	 *
	 * Si no hay usuario autenticado, redirige al login con un parámetro especial.
	 */

	@GetMapping("/verify-email-required")
	public String verifyEmailRequired(Model model) {
		model.addAttribute("pageTitle", "Verificación de Email Requerida");

		// Obtiene autenticación actual desde el contexto de seguridad
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String userEmail = null;
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {
			userEmail = authentication.getName();

			// Obtener el usuario completo de la base de datos para asegurar que tenemos el
			// email correcto
			Optional<User> userOpt = userRepository.findByEmail(userEmail);
			if (userOpt.isPresent()) {
				User user = userOpt.get();
				model.addAttribute("userEmail", user.getEmail());
				model.addAttribute("userFirstName", user.getFirstName());
			} else {
				model.addAttribute("userEmail", userEmail);
			}
		} else {
			// Si no está autenticado, redirige al login
			return "redirect:/auth/login?verification_required=true";
		}

		return "auth/verify-email-required";
	}
}