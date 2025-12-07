package com.empleaconecta.controller;

import com.empleaconecta.service.AdminStatsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Controlador para el módulo de estadísticas del sistema dentro del panel de
 * administración.
 *
 * Funcionalidades principales: 
 * 1: Mostrar estadísticas generales en la vista HTML. 
 * 2: Exportar estadísticas a formato CSV para análisis externo.
 *
 * Acceso restringido exclusivamente a usuarios con rol ADMIN.
 */
@Controller
@RequestMapping("/admin/stats")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatsController {

	@Autowired
	private AdminStatsService adminStatsService;

	/**
	 * Muestra la página principal de estadísticas cargando todos los datos
	 * devueltos por el servicio AdminStatsService.
	 */
	@GetMapping
	public String showStats(Model model) {
		Map<String, Object> stats = adminStatsService.getSystemStats();

		// Agrega todas las estadísticas al modelo
		model.addAllAttributes(stats);
		model.addAttribute("pageTitle", "Estadísticas del Sistema");

		return "admin/stats";
	}

	/**
	 * Exporta las estadísticas del sistema a un archivo CSV descargable.
	 *
	 * @param format   formato solicitado (actualmente solo csv)
	 * @param response objeto HttpServletResponse para configurar la descarga
	 */
	@GetMapping("/export")
	public void exportStats(@RequestParam(defaultValue = "csv") String format, HttpServletResponse response)
			throws IOException {
		Map<String, Object> stats = adminStatsService.getSystemStats();
		// Solo se soporta CSV por ahora
		if ("csv".equalsIgnoreCase(format)) {
			// Configura cabeceras de respuesta para descarga
			response.setContentType("text/csv");
			response.setHeader("Content-Disposition", "attachment; filename=estadisticas_"
					+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");

			PrintWriter writer = response.getWriter();
			// Cabecera del CSV
			writer.println("Métrica,Valor");
			// Exportación de estadísticas
			writer.println("Total Usuarios," + stats.get("totalUsers"));
			writer.println("Total Candidatos," + stats.get("totalCandidates"));
			writer.println("Total Empresas," + stats.get("totalCompanies"));
			writer.println("Total Administradores," + stats.get("totalAdmins"));
			writer.println("Usuarios Habilitados," + stats.get("enabledUsers"));
			writer.println("Total Ofertas," + stats.get("totalOffers"));
			writer.println("Ofertas Publicadas," + stats.get("publishedOffers"));
			writer.println("Ofertas Activas," + stats.get("activeOffers"));
			writer.println("Ofertas Borradores," + stats.get("draftOffers"));
			writer.println("Ofertas Cerradas," + stats.get("closedOffers"));
			writer.println("Total Aplicaciones," + stats.get("totalApplications"));
			writer.println("Aplicaciones Aplicadas," + stats.get("appliedApplications"));
			writer.println("Aplicaciones Revisadas," + stats.get("reviewedApplications"));
			writer.println("Aplicaciones Aceptadas," + stats.get("acceptedApplications"));
			writer.println("Aplicaciones Rechazadas," + stats.get("rejectedApplications"));
			writer.println("Aplicaciones Contratadas," + stats.get("hiredApplications"));
			writer.println("Total Contrataciones," + stats.get("totalHires"));
			writer.println("Nuevos Usuarios Hoy," + stats.get("newUsersToday"));
			writer.println("Nuevas Ofertas Hoy," + stats.get("newOffersToday"));
			writer.println("Nuevas Aplicaciones Hoy," + stats.get("newApplicationsToday"));
			writer.println("Nuevos Usuarios Esta Semana," + stats.get("newUsersThisWeek"));
			writer.println("Nuevas Ofertas Esta Semana," + stats.get("newOffersThisWeek"));
			writer.println("Nuevas Aplicaciones Esta Semana," + stats.get("newApplicationsThisWeek"));
			writer.println("Nuevos Usuarios Este Mes," + stats.get("newUsersThisMonth"));
			writer.println("Nuevas Ofertas Este Mes," + stats.get("newOffersThisMonth"));
			writer.println("Nuevas Aplicaciones Este Mes," + stats.get("newApplicationsThisMonth"));
			writer.flush();
		}
	}
}
