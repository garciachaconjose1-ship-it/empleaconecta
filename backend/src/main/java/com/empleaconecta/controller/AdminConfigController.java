package com.empleaconecta.controller;

import com.empleaconecta.model.Role;
import com.empleaconecta.model.Skill;
import com.empleaconecta.service.AdminConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador del panel de administración para la gestión de configuraciones
 * globales del sistema, como habilidades (Skill) y roles (Role).
 *
 * Funcionalidades principales: 
 * 1: Listar, crear, editar y eliminar habilidades.
 * 2: Listar, crear, editar y eliminar roles. 
 * 3: Enviar mensajes de éxito/error mediante RedirectAttributes.
 *
 * Todas las rutas requieren rol ADMIN.
 */
@Controller
@RequestMapping("/admin/config")
@PreAuthorize("hasRole('ADMIN')")
public class AdminConfigController {

	@Autowired
	private AdminConfigService adminConfigService;

	/**
	 * Página principal del módulo de configuración.
	 */
	@GetMapping
	public String index(Model model) {
		model.addAttribute("pageTitle", "Configuración del Sistema");
		return "admin/config/index";
	}

	// -------------------------------------------------------------
	// Gestión de Habilidades (Skills)
	// -------------------------------------------------------------

	/**
	 * Muestra la lista de habilidades registradas en el sistema.
	 */
	@GetMapping("/skills")
	public String skills(Model model) {
		List<Skill> skills = adminConfigService.getAllSkills();
		model.addAttribute("skills", skills);
		model.addAttribute("pageTitle", "Gestión de Habilidades");
		return "admin/config/skills";
	}

	/**
	 * Crea una nueva habilidad.
	 */

	@PostMapping("/skills")
	public String createSkill(@RequestParam String name, @RequestParam(required = false) String category,
			RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.createSkill(name, category);
			redirectAttributes.addFlashAttribute("success", "Habilidad creada correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/skills";
	}

	/**
	 * Actualiza los datos de una habilidad existente.
	 */

	@PostMapping("/skills/{id}/update")
	public String updateSkill(@PathVariable Long id, @RequestParam String name,
			@RequestParam(required = false) String category, RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.updateSkill(id, name, category);
			redirectAttributes.addFlashAttribute("success", "Habilidad actualizada correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/skills";
	}

	/**
	 * Elimina una habilidad.
	 */

	@PostMapping("/skills/{id}/delete")
	public String deleteSkill(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.deleteSkill(id);
			redirectAttributes.addFlashAttribute("success", "Habilidad eliminada correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/skills";
	}

	// -------------------------------------------------------------
	// Gestión de Roles
	// -------------------------------------------------------------

	/**
	 * Muestra todos los roles del sistema.
	 */
	@GetMapping("/roles")
	public String roles(Model model) {
		List<Role> roles = adminConfigService.getAllRoles();
		model.addAttribute("roles", roles);
		model.addAttribute("pageTitle", "Gestión de Roles");
		return "admin/config/roles";
	}

	/**
	 * Crea un nuevo rol.
	 */

	@PostMapping("/roles")
	public String createRole(@RequestParam String name, @RequestParam(required = false) String description,
			RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.createRole(name, description);
			redirectAttributes.addFlashAttribute("success", "Rol creado correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/roles";
	}

	/**
	 * Actualiza un rol existente.
	 */

	@PostMapping("/roles/{id}/update")
	public String updateRole(@PathVariable Long id, @RequestParam String name,
			@RequestParam(required = false) String description, RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.updateRole(id, name, description);
			redirectAttributes.addFlashAttribute("success", "Rol actualizado correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/roles";
	}

	/**
	 * Elimina un rol.
	 */
	@PostMapping("/roles/{id}/delete")
	public String deleteRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			adminConfigService.deleteRole(id);
			redirectAttributes.addFlashAttribute("success", "Rol eliminado correctamente.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/config/roles";
	}
}
