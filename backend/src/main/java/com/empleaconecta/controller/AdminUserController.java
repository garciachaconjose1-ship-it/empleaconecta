package com.empleaconecta.controller;

import com.empleaconecta.model.Role;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.RoleRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controlador para la gestión de usuarios desde el panel de administración.
 * 
 * Solo accesible para usuarios con rol ADMIN. Permite: 
 * - Listar usuarios con paginación y búsqueda. 
 * - Ver el detalle de un usuario. 
 * - Editar sus datos y roles. 
 * - Habilitar / deshabilitar usuarios. 
 * - Eliminar usuarios.
 */
@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	/**
	 * Lista de usuarios con paginación y filtro de búsqueda opcional.
	 *
	 * @param page   número de página (base 0).
	 * @param size   tamaño de página (número de usuarios por página).
	 * @param search texto de búsqueda para email, nombre o apellidos.
	 * @param model  modelo para pasar datos a la vista.
	 * @return vista de listado de usuarios.
	 */
	@GetMapping
	public String listUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String search, Model model) {
		// Configuración de paginación: ordenamos por fecha de creación descendente
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<User> usersPage;
		// Si hay texto de búsqueda, filtramos por email, nombre o apellido
		if (search != null && !search.trim().isEmpty()) {
			usersPage = userRepository
					.findByEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
							search.trim(), search.trim(), search.trim(), pageable);
		} else {
			// Si no hay búsqueda, obtenemos todos los usuarios paginados
			usersPage = userRepository.findAll(pageable);
		}
		// Datos para la vista Thymeleaf
		model.addAttribute("users", usersPage.getContent());
		model.addAttribute("currentPage", page + 1);
		model.addAttribute("totalPages", usersPage.getTotalPages());
		model.addAttribute("totalUsers", usersPage.getTotalElements());
		model.addAttribute("search", search);
		model.addAttribute("allRoles", roleRepository.findAll());
		model.addAttribute("pageTitle", "Gestión de Usuarios");

		return "admin/users/list";
	}

	/**
	 * Muestra el detalle de un usuario concreto.
	 *
	 * @param id                 identificador del usuario.
	 * @param model              modelo para la vista.
	 * @param redirectAttributes mensajes flash para redirección.
	 * @return vista de detalle de usuario o redirección al listado si no existe.
	 */
	@GetMapping("/{id}")
	public String viewUser(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		// Buscamos el usuario por id; si no existe devolvemos null
		User user = userRepository.findById(id).orElse(null);

		if (user == null) {
			// Mensaje de error y redirección si el usuario no existe
			redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
			return "redirect:/admin/users";
		}

		model.addAttribute("user", user);
		model.addAttribute("allRoles", roleRepository.findAll());
		model.addAttribute("pageTitle", "Detalles de Usuario");

		return "admin/users/view";
	}

	/**
	 * Muestra el formulario de edición para un usuario concreto.
	 *
	 * @param id                 identificador del usuario.
	 * @param model              modelo para la vista.
	 * @param redirectAttributes mensajes flash para redirección.
	 * @return vista de edición o redirección si el usuario no existe.
	 */
	@GetMapping("/{id}/edit")
	public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		User user = userRepository.findById(id).orElse(null);

		if (user == null) {
			redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
			return "redirect:/admin/users";
		}

		model.addAttribute("user", user);
		model.addAttribute("allRoles", roleRepository.findAll());
		model.addAttribute("pageTitle", "Editar Usuario");

		return "admin/users/edit";
	}

	/**
	 * Procesa la actualización de un usuario (datos básicos, contraseña y roles).
	 *
	 * Todos los campos son opcionales; solo se actualizan si vienen informados.
	 *
	 * @param id                 identificador del usuario.
	 * @param email              email (se valida que no esté duplicado).
	 * @param firstName          nombre.
	 * @param lastName           apellidos.
	 * @param phone              teléfono
	 * @param password           nueva contraseña (si no viene vacía se
	 *                           re-codifica).
	 * @param enabled            indica si el usuario está habilitado.
	 * @param emailVerified      indica si el email está verificado.
	 * @param roleIds            lista de ids de roles seleccionados.
	 * @param redirectAttributes mensajes flash para mostrar en la vista.
	 * @return redirección al detalle del usuario o a edición si hay errores.
	 */

	@PostMapping("/{id}/update")
	public String updateUser(@PathVariable Long id, @RequestParam(required = false) String email,
			@RequestParam(required = false) String firstName, @RequestParam(required = false) String lastName,
			@RequestParam(required = false) String phone, @RequestParam(required = false) String password,
			@RequestParam(required = false) Boolean enabled, @RequestParam(required = false) Boolean emailVerified,
			@RequestParam(required = false) List<Long> roleIds, RedirectAttributes redirectAttributes) {

		User user = userRepository.findById(id).orElse(null);

		if (user == null) {
			redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
			return "redirect:/admin/users";
		}

		// Actualiza campos básicos
		if (email != null && !email.trim().isEmpty()) {
			// Verificar que el email no esté en uso por otro usuario
			User existingUser = userRepository.findByEmail(email.trim()).orElse(null);
			if (existingUser != null && !existingUser.getId().equals(id)) {
				redirectAttributes.addFlashAttribute("error", "El email ya está en uso por otro usuario");
				return "redirect:/admin/users/" + id + "/edit";
			}
			user.setEmail(email.trim());
		}

		if (firstName != null) {
			user.setFirstName(firstName.trim());
		}
		if (lastName != null) {
			user.setLastName(lastName.trim());
		}
		if (phone != null) {
			// Si el teléfono viene vacío, se guarda como null
			user.setPhone(phone.trim().isEmpty() ? null : phone.trim());
		}
		if (password != null && !password.trim().isEmpty()) {
			user.setPassword(passwordEncoder.encode(password.trim()));
		}
		// Flags booleanos de estado y verificación de email
		if (enabled != null) {
			user.setEnabled(enabled);
		}
		if (emailVerified != null) {
			user.setEmailVerified(emailVerified);
		}

		// Actualiza roles de usuario
		if (roleIds != null) {
			Set<Role> roles = new HashSet<>();
			for (Long roleId : roleIds) {
				Role role = roleRepository.findById(roleId).orElse(null);
				if (role != null) {
					roles.add(role);
				}
			}

			if (!roles.isEmpty()) {
				user.setRoles(roles);
			}
		}
		// Guardamos cambios en base de datos
		userRepository.save(user);
		redirectAttributes.addFlashAttribute("success", "Usuario actualizado exitosamente");
		return "redirect:/admin/users/" + id;
	}

	/**
	 * Alterna el estado habilitado / deshabilitado de un usuario.
	 *
	 * @param id                 identificador del usuario.
	 * @param redirectAttributes mensajes para la vista.
	 * @return redirección al detalle del usuario.
	 */
	@PostMapping("/{id}/toggle-enabled")
	public String toggleEnabled(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		User user = userRepository.findById(id).orElse(null);

		if (user == null) {
			redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
			return "redirect:/admin/users";
		}
		// Invertimos el valor actual de enabled
		user.setEnabled(!user.getEnabled());
		userRepository.save(user);
		// Mensaje en función del nuevo estado
		String message = user.getEnabled() ? "Usuario habilitado exitosamente" : "Usuario deshabilitado exitosamente";
		redirectAttributes.addFlashAttribute("success", message);
		return "redirect:/admin/users/" + id;
	}

	/**
	 * Elimina un usuario, evitando borrar el último administrador del sistema.
	 *
	 * @param id                 identificador del usuario.
	 * @param redirectAttributes mensajes.
	 * @return redirección al listado o al detalle, según el caso.
	 */
	@PostMapping("/{id}/delete")
	public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		User user = userRepository.findById(id).orElse(null);

		if (user == null) {
			redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
			return "redirect:/admin/users";
		}

		// Verificamos que no sea el último admin
		boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

		if (isAdmin) {
			// Contamos cuántos usuarios admin hay en total
			long adminCount = userRepository.findAll().stream()
					.filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN"))).count();
			// Si solo hay uno, no permitimos eliminarlo para no dejar el sistema sin admins
			if (adminCount <= 1) {
				redirectAttributes.addFlashAttribute("error",
						"No se puede eliminar el último administrador del sistema");
				return "redirect:/admin/users/" + id;
			}
		}
		// Eliminamos el usuario definitivamente
		userRepository.delete(user);
		redirectAttributes.addFlashAttribute("success", "Usuario eliminado exitosamente");
		return "redirect:/admin/users";
	}
}
