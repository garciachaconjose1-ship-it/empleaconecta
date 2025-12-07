package com.empleaconecta.controller;

import com.empleaconecta.model.AuditLog;
import com.empleaconecta.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador para la gestión y visualización de logs de auditoría dentro del
 * panel administrativo.
 *
 * Funciones principales: 
 * 1: Mostrar los registros paginados. 
 * 2: Permitir filtrado por tipo de acción o tipo de entidad. 
 * 3: Ordenar los logs por fecha descendente.
 *
 * Accesible únicamente para usuarios con rol ADMIN.
 */
@Controller
@RequestMapping("/admin/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAuditLogController {

	@Autowired
	private AuditLogService auditLogService;

	/**
	 * Muestra la lista de logs de auditoría con paginación y filtros opcionales.
	 *
	 * @param page       número de página (por defecto 0)
	 * @param size       tamaño de página (por defecto 20)
	 * @param action     filtro por acción (opcional)
	 * @param entityType filtro por tipo de entidad (opcional)
	 * @param model      modelo para la vista Thymeleaf
	 * @return plantilla HTML de listado de logs
	 */
	@GetMapping
	public String listLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			@RequestParam(required = false) String action, @RequestParam(required = false) String entityType,
			Model model) {
		// Configuración de paginación y orden (más recientes arriba)
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<AuditLog> logsPage;
		// Filtros opcionales por acción o entidad
		if (action != null && !action.trim().isEmpty()) {
			logsPage = auditLogService.getLogsByAction(action, pageable);
		} else if (entityType != null && !entityType.trim().isEmpty()) {
			logsPage = auditLogService.getLogsByAction(entityType, pageable);
		} else {
			logsPage = auditLogService.getAllLogs(pageable);
		}
		// Datos enviados a la plantilla
		model.addAttribute("logs", logsPage.getContent());
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", logsPage.getTotalPages());
		model.addAttribute("totalLogs", logsPage.getTotalElements());
		model.addAttribute("action", action);
		model.addAttribute("entityType", entityType);
		model.addAttribute("pageTitle", "Logs de Auditoría");

		return "admin/audit-logs/list";
	}
}
