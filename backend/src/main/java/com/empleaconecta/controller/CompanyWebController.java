package com.empleaconecta.controller;

import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Company;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador web (Thymeleaf) para la gestión de empresas.
 *
 * Ruta base: /companies
 *
 * Funcionalidades principales: 
 * - Registrar una nueva empresa asociada al usuario actual. 
 * - Listar las empresas del usuario. 
 * - Gestionar el video corporativo de cada empresa (subida y borrado).
 */
@Controller
@RequestMapping("/companies")
public class CompanyWebController {

	@Autowired
	private CompanyService companyService;

	/**
	 * Muestra el formulario para registrar una nueva empresa.
	 *
	 * GET /companies/create
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 */

	@GetMapping("/create")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String showCreateCompanyForm(Model model) {
		model.addAttribute("company", new Company());
		model.addAttribute("pageTitle", "Registrar Mi Empresa");
		return "companies/create";
	}

	/**
	 * Procesa el alta de una nueva empresa asociada al usuario autenticado.
	 *
	 * POST /companies/create
	 *
	 * El objeto Company se rellena automáticamente con los campos del formulario.
	 */

	@PostMapping("/create")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String createCompany(Company company, @AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {
		try {
			// Crea la empresa asociándola al usuario actual (según su id)
			Company savedCompany = companyService.createCompany(company, userDetails.getId());
			redirectAttributes.addFlashAttribute("success",
					"Empresa registrada exitosamente: " + savedCompany.getName());
			// Tras crear, redirigimos al dashboard
			return "redirect:/dashboard";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al registrar la empresa: " + e.getMessage());
			return "redirect:/companies/create";
		}
	}

	/**
	 * Muestra la lista de empresas del usuario autenticado.
	 *
	 * GET /companies/my
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 */

	@GetMapping("/my")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String getMyCompanies(Model model, @AuthenticationPrincipal UserDetailsImpl userDetails) {
		// Obtiene empresas asociadas al usuario actual
		List<Company> companies = companyService.getCompaniesByUserId(userDetails.getId());
		model.addAttribute("companies", companies);
		model.addAttribute("pageTitle", "Mis Empresas");
		return "companies/list";
	}

	/**
	 * Muestra el formulario de gestión del vídeo corporativo de una empresa.
	 *
	 * GET /companies/{id}/manage-video
	 *
	 * Solo accesible para roles COMPANY o ADMIN. Se verifica que la empresa
	 * pertenece al usuario actual (en el servicio).
	 */
	@GetMapping("/{id}/manage-video")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String showManageVideoForm(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl userDetails,
			Model model) {
		try {
			// Obtiene la empresa, validando que pertenece al usuario
			Company company = companyService.getCompanyByIdAndUserId(id, userDetails.getId());
			model.addAttribute("company", company);
			model.addAttribute("pageTitle", "Gestionar Video - " + company.getName());
			return "companies/manage-video";
		} catch (ResourceNotFoundException e) {
			model.addAttribute("error", "Empresa no encontrada.");
			return "redirect:/companies/my";
		}
	}

	/**
	 * Maneja la subida o actualización del vídeo de la empresa.
	 *
	 * POST /companies/{id}/video/upload
	 *
	 * El archivo se recibe como MultipartFile y se delega el tratamiento al
	 * servicio. Se diferencia si el usuario es admin para permitir operaciones
	 * especiales.
	 */
	@PostMapping("/{id}/video/upload")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String uploadCompanyVideo(@PathVariable Long id, @RequestParam("video") MultipartFile videoFile,
			@AuthenticationPrincipal UserDetailsImpl userDetails, RedirectAttributes redirectAttributes) {

		try {
			// hasAdminRole indica si el usuario autenticado es ADMIN
			companyService.uploadCompanyVideo(id, userDetails.getId(), hasAdminRole(userDetails), videoFile);
			redirectAttributes.addFlashAttribute("success", "Video de la empresa actualizado correctamente.");
		} catch (BadRequestException | ResourceNotFoundException e) {
			// Errores de validación o de recursos
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		} catch (Exception e) {
			// Errores inexperados
			redirectAttributes.addFlashAttribute("error", "Error al subir el video: " + e.getMessage());
		}
		return "redirect:/companies/" + id + "/manage-video";
	}

	/**
	 * Elimina el vídeo asociado a una empresa.
	 *
	 * POST /companies/{id}/video/delete
	 *
	 * Solo accesible para roles COMPANY o ADMIN.
	 */
	@PostMapping("/{id}/video/delete")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN')")
	public String removeCompanyVideo(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl userDetails,
			RedirectAttributes redirectAttributes) {

		try {
			companyService.removeCompanyVideo(id, userDetails.getId(), hasAdminRole(userDetails));
			redirectAttributes.addFlashAttribute("success", "Video eliminado correctamente.");
		} catch (BadRequestException | ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al eliminar el video: " + e.getMessage());
		}
		return "redirect:/companies/" + id + "/manage-video";
	}

	/**
	 * Método auxiliar para comprobar si el usuario autenticado tiene rol ADMIN.
	 *
	 * @param userDetails datos del usuario autenticado.
	 * @return true si el usuario tiene la autoridad ROLE_ADMIN.
	 */
	private boolean hasAdminRole(UserDetailsImpl userDetails) {
		if (userDetails == null || userDetails.getAuthorities() == null) {
			return false;
		}
		return userDetails.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
	}
}
