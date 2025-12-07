package com.empleaconecta.controller;

import com.empleaconecta.dto.SubmitSurveyResponseRequest;
import com.empleaconecta.dto.SurveyQuestion;
import com.empleaconecta.model.SatisfactionSurvey;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.SatisfactionSurveyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador web para gestionar la visualización y respuesta de cuestionarios
 * de satisfacción dentro de la plataforma.
 *
 * Ruta base: /surveys
 *
 * Funcionalidades principales: 
 * - Listado de cuestionarios activos según tipo de usuario. 
 * - Visualización del contenido de un cuestionario. 
 * - Envío de respuestas por parte del usuario.
 *
 * Permite diferenciar el acceso según el rol: 
 * - CANDIDATE 
 * - COMPANY 
 * - ALL (acceso universal)
 */
@Controller
@RequestMapping("/surveys")
public class SurveyController {

	@Autowired
	private SatisfactionSurveyService surveyService;

	@Autowired
	private UserRepository userRepository;

	/**
	 * Muestra la lista de cuestionarios disponibles para el usuario actual.
	 *
	 * GET /surveys
	 *
	 * Lógica: 
	 * - Determina el tipo de usuario actual: CANDIDATE, COMPANY o null si es anónimo. 
	 * - Carga solamente los cuestionarios cuyo "targetType" coincida. 
	 * - Si el usuario es anónimo, solo ve los cuestionarios con targetType ALL.
	 */

	@GetMapping
	public String listSurveys(Model model) {
		// Determina tipo de usuario
		String userType = getUserType();
		List<SatisfactionSurvey> surveys;

		if (userType != null) {
			surveys = surveyService.getActiveSurveysByTargetType(userType);
		} else {
			// Usuario no autenticado, mostrar solo cuestionarios para "ALL"
			surveys = surveyService.getActiveSurveysByTargetType("ALL");
		}

		model.addAttribute("surveys", surveys);
		model.addAttribute("pageTitle", "Cuestionarios de Satisfacción");
		return "surveys/list";
	}

	/**
	 * Muestra un cuestionario para responderlo.
	 *
	 * GET /surveys/{id}
	 *
	 * Validaciones realizadas: 
	 * - El cuestionario existe y está activo. 
	 * - El usuario tiene permiso para acceder según el targetType. 
	 * - El usuario no ha respondido antes al cuestionario.
	 */
	@GetMapping("/{id}")
	public String showSurvey(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);

			if (!survey.getActive()) {
				redirectAttributes.addFlashAttribute("error", "Este cuestionario no está disponible.");
				return "redirect:/surveys";
			}

			// Verifica si el usuario puede responder este cuestionario
			String userType = getUserType();
			if (!canUserAccessSurvey(survey, userType)) {
				redirectAttributes.addFlashAttribute("error", "No tienes acceso a este cuestionario.");
				return "redirect:/surveys";
			}

			// Verifica si el usuario ya respondió
			Long userId = getCurrentUserId();
			boolean hasResponded = surveyService.hasUserResponded(id, userId);
			if (hasResponded) {
				model.addAttribute("hasResponded", true);
				model.addAttribute("message", "Ya has respondido este cuestionario. ¡Gracias por tu participación!");
			} else {
				model.addAttribute("hasResponded", false);
				var questions = surveyService.getSurveyQuestions(id);
				model.addAttribute("questions", questions);
			}

			model.addAttribute("survey", survey);
			model.addAttribute("pageTitle", survey.getTitle());
			return "surveys/respond";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al cargar el cuestionario: " + e.getMessage());
			return "redirect:/surveys";
		}
	}

	/**
	 * Procesa las respuestas del usuario.
	 *
	 * POST /surveys/{id}/submit
	 *
	 * Funciones: 
	 * - Recupera las respuestas enviadas desde el formulario. 
	 * - Convierte tipos según el tipo de pregunta (texto, escala numérica, opción, etc.). 
	 * - Valida que el usuario no haya respondido previamente. 
	 * - Envía las respuestas al servicio para su almacenamiento.
	 */
	@PostMapping("/{id}/submit")
	public String submitResponse(@PathVariable Long id, @RequestParam Map<String, String> allParams, Model model,
			RedirectAttributes redirectAttributes) {

		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);

			if (!survey.getActive()) {
				redirectAttributes.addFlashAttribute("error", "Este cuestionario no está disponible.");
				return "redirect:/surveys";
			}

			// Verifica si el usuario ya respondió
			Long userId = getCurrentUserId();
			if (userId != null && surveyService.hasUserResponded(id, userId)) {
				redirectAttributes.addFlashAttribute("error", "Ya has respondido este cuestionario.");
				return "redirect:/surveys/" + id;
			}

			List<SurveyQuestion> questions = surveyService.getSurveyQuestions(id);

			// Construye el mapa de respuestas desde los parámetros, convirtiendo tipos
			// según corresponda
			Map<String, Object> responses = new HashMap<>();
			for (SurveyQuestion question : questions) {
				String paramKey = "responses[" + question.getId() + "]";
				if (!allParams.containsKey(paramKey)) {
					continue;
				}
				String rawValue = allParams.get(paramKey);
				if (rawValue == null || rawValue.trim().isEmpty()) {
					continue;
				}

				Object valueObject = rawValue;
				if ("SCALE".equalsIgnoreCase(question.getType())) {
					try {
						valueObject = Integer.valueOf(Integer.parseInt(rawValue.trim()));
					} catch (NumberFormatException ex) {
						model.addAttribute("survey", survey);
						model.addAttribute("questions", questions);
						model.addAttribute("hasResponded", false);
						model.addAttribute("pageTitle", survey.getTitle());
						model.addAttribute("error", String.format("La respuesta para \"%s\" debe ser un número válido.",
								question.getQuestion()));
						return "surveys/respond";
					}
				}

				responses.put(question.getId(), valueObject);
			}

			if (responses.isEmpty()) {
				model.addAttribute("survey", survey);
				model.addAttribute("questions", questions);
				model.addAttribute("hasResponded", false);
				model.addAttribute("pageTitle", survey.getTitle());
				model.addAttribute("error", "Debes responder al menos una pregunta.");
				return "surveys/respond";
			}

			SubmitSurveyResponseRequest responseRequest = new SubmitSurveyResponseRequest();
			responseRequest.setResponses(responses);

			surveyService.submitResponse(id, responseRequest, userId);
			redirectAttributes.addFlashAttribute("success",
					"¡Gracias por tu participación! Tu respuesta ha sido registrada.");
			return "redirect:/surveys/" + id;
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al enviar la respuesta: " + e.getMessage());
			return "redirect:/surveys/" + id;
		}
	}

	/**
	 * Determinamos el tipo del usuario autenticado: CANDIDATE, COMPANY o null si es
	 * anónimo.
	 */
	private String getUserType() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {

			if (authentication.getPrincipal() instanceof UserDetailsImpl) {
				UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
				Optional<User> userOpt = userRepository.findById(userDetails.getId());

				if (userOpt.isPresent()) {
					User user = userOpt.get();
					String role = user.getRoles().iterator().next().getName();
					if (role.equals("ROLE_CANDIDATE")) {
						return "CANDIDATE";
					} else if (role.equals("ROLE_COMPANY")) {
						return "COMPANY";
					}
				}
			}
		}
		return null; // Usuario no autenticado
	}

	private Long getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getName().equals("anonymousUser")) {

			if (authentication.getPrincipal() instanceof UserDetailsImpl) {
				UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
				return userDetails.getId();
			}
		}
		return null;
	}

	private boolean canUserAccessSurvey(SatisfactionSurvey survey, String userType) {
		String targetType = survey.getTargetType();
		if ("ALL".equals(targetType)) {
			return true;
		}
		if (userType == null) {
			return false; // Usuario no autenticado no puede acceder a cuestionarios específicos
		}
		return targetType.equals(userType);
	}
}
