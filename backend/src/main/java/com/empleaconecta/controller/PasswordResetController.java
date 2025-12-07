package com.empleaconecta.controller;

import com.empleaconecta.model.PasswordResetToken;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.PasswordResetTokenRepository;
import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Controlador web (Thymeleaf) para el flujo de recuperación y restablecimiento
 * de contraseña mediante token.
 *
 * Ruta base compartida: /auth
 *
 * Flujo completo: 
 * 1. Usuario solicita recuperar la contraseña. 
 * 2. Se genera y envía un token de reseteo por email. 
 * 3. Usuario accede al enlace con token.
 * 4. Usuario introduce nueva contraseña. 
 * 5. Se valida el token y se actualiza la contraseña.
 */
@Controller
@RequestMapping("/auth")
public class PasswordResetController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EmailService emailService;

	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;

	/**
	 * Muestra el formulario de "He olvidado mi contraseña".
	 *
	 * GET /auth/forgot-password
	 *
	 * Solo requiere email. No se revela si el email existe o no por motivos de seguridad.
	 */
	@GetMapping("/forgot-password")
	public String forgotPassword(Model model) {
		model.addAttribute("pageTitle", "Recuperar Contraseña");
		return "auth/forgot-password";
	}

	/**
	 * Procesa la solicitud de recuperación de contraseña.
	 *
	 * POST /auth/forgot-password
	 *
	 * Pasos: 
	 * - Busca el usuario por email. 
	 * - Elimina tokens anteriores de ese usuario. 
	 * - Crea un nuevo PasswordResetToken. 
	 * - Envía un email con enlace de recuperación.
	 *
	 * Importante: 
	 * - Por seguridad SIEMPRE muestra el mismo mensaje, exista o no el email en el sistema.
	 */
	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam("email") String email, Model model) {
		try {
			Optional<User> userOpt = userRepository.findByEmail(email);

			if (userOpt.isPresent()) {
				User user = userOpt.get();

				// Elimina tokens anteriores del usuario (solo permite un token activo)
				passwordResetTokenRepository.deleteByUser(user);

				// Crea y guarda nuevo token de reset
				PasswordResetToken resetToken = new PasswordResetToken(user);
				passwordResetTokenRepository.save(resetToken);

				// Envia email de recuperación
				try {
					String userName = user.getFirstName() != null ? user.getFirstName() : "Usuario";
					emailService.sendPasswordResetEmail(user.getEmail(), resetToken.getToken(), userName);
					model.addAttribute("success",
							"Si el email existe en nuestro sistema, recibirás un enlace para restablecer tu contraseña.");
				} catch (Exception e) {
					// Por seguridad, no revelamos si el email existe o no
					model.addAttribute("success",
							"Si el email existe en nuestro sistema, recibirás un enlace para restablecer tu contraseña.");
				}

			} else {
				// Por seguridad, no revelamos si el email existe o no
				model.addAttribute("success",
						"Si el email existe en nuestro sistema, recibirás un enlace para restablecer tu contraseña.");
			}

		} catch (Exception e) {
			model.addAttribute("error", "Error al procesar la solicitud: " + e.getMessage());
		}

		return "auth/forgot-password";
	}

	/**
	 * Muestra el formulario para introducir la nueva contraseña.
	 *
	 * Valida: 
	 * - Que el token exista. 
	 * - Que no esté expirado. 
	 * - Que no se haya usado previamente.
	 */
	@GetMapping("/reset-password")
	public String resetPassword(@RequestParam(required = false) String token, Model model) {
		if (token == null || token.trim().isEmpty()) {
			model.addAttribute("error", "Token de recuperación inválido o expirado.");
			return "auth/reset-password";
		}

		// Valida que el token existe y no está expirado
		Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(token);
		if (tokenOpt.isEmpty()) {
			model.addAttribute("error", "Token de recuperación inválido o expirado.");
			return "auth/reset-password";
		}

		PasswordResetToken resetToken = tokenOpt.get();
		if (resetToken.isExpired() || resetToken.getUsed()) {
			model.addAttribute("error", "Token de recuperación inválido o expirado.");
			return "auth/reset-password";
		}

		model.addAttribute("pageTitle", "Restablecer Contraseña");
		model.addAttribute("token", token);
		return "auth/reset-password";
	}

	/**
	 * Procesa el cambio de contraseña a partir de un token válido.
	 *
	 * POST /auth/reset-password
	 *
	 * Valida: 
	 * - Coincidencia entre password y confirmPassword. 
	 * - Longitud mínima de la contraseña. 
	 * - Que el token exista, no esté expirado y no se haya usado ya.
	 *
	 * Si es correcto: 
	 * - Actualiza la contraseña en el usuario (encriptada). 
	 * - Marca el token como "used".
	 */
	@PostMapping("/reset-password")
	@Transactional
	public String processResetPassword(@RequestParam("token") String token, @RequestParam("password") String password,
			@RequestParam("confirmPassword") String confirmPassword, Model model) {

		try {
			// Valida contraseñas
			if (!password.equals(confirmPassword)) {
				model.addAttribute("error", "Las contraseñas no coinciden.");
				model.addAttribute("token", token);
				return "auth/reset-password";
			}
			// Valida longitud mínima
			if (password.length() < 6) {
				model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
				model.addAttribute("token", token);
				return "auth/reset-password";
			}

			// Valida y obtiene el token
			Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(token);
			if (tokenOpt.isEmpty()) {
				model.addAttribute("error", "Token de recuperación inválido o expirado.");
				return "auth/reset-password";
			}

			PasswordResetToken resetToken = tokenOpt.get();

			// Valida estado del token
			if (resetToken.isExpired()) {
				model.addAttribute("error", "Token de recuperación expirado. Por favor, solicita uno nuevo.");
				return "auth/reset-password";
			}

			if (resetToken.getUsed()) {
				model.addAttribute("error", "Este token ya ha sido utilizado. Por favor, solicita uno nuevo.");
				return "auth/reset-password";
			}

			// Actualiza contraseña del usuario
			User user = resetToken.getUser();
			user.setPassword(passwordEncoder.encode(password));
			userRepository.save(user);

			// Marca el token como usado
			resetToken.setUsed(true);
			passwordResetTokenRepository.save(resetToken);

			model.addAttribute("success",
					"Tu contraseña ha sido restablecida exitosamente. Puedes iniciar sesión con tu nueva contraseña.");

		} catch (Exception e) {
			model.addAttribute("error", "Error al restablecer la contraseña: " + e.getMessage());
			model.addAttribute("token", token);
			return "auth/reset-password";
		}

		return "auth/reset-password";
	}
}
