package com.empleaconecta.controller;

import com.empleaconecta.dto.CreateSurveyRequest;
import com.empleaconecta.dto.SurveyQuestion;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.SatisfactionSurvey;
import com.empleaconecta.model.SurveyResponse;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.EmailService;
import com.empleaconecta.service.SatisfactionSurveyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.empleaconecta.repository.UserRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Controlador del panel de administración para la gestión de cuestionarios de
 * satisfacción.
 *
 * Funcionalidades: 
 * 1: Listar, crear, ver y eliminar cuestionarios. 
 * 2: Ver resultados y estadísticas. 
 * 3: Activar o desactivar cuestionarios. 
 * 4: Enviar invitaciones por email a los usuarios.
 */
@Controller
@RequestMapping("/admin/surveys")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSurveyController {

	private static final Logger logger = LoggerFactory.getLogger(AdminSurveyController.class);

	@Autowired
	private SatisfactionSurveyService surveyService;

	@Autowired
	private EmailService emailService;

	@Autowired
	private UserRepository userRepository;

	/**
	 * Muestra la lista de cuestionarios junto con el número de respuestas de cada
	 * uno.
	 */
	@GetMapping
	public String listSurveys(Model model) {
		List<SatisfactionSurvey> surveys = surveyService.getAllSurveys();
		Map<Long, Long> responseCounts = new java.util.HashMap<>();
		for (SatisfactionSurvey survey : surveys) {
			responseCounts.put(survey.getId(), surveyService.getResponseCount(survey.getId()));
		}
		model.addAttribute("surveys", surveys);
		model.addAttribute("surveyResponseCounts", responseCounts);
		model.addAttribute("pageTitle", "Cuestionarios de Satisfacción");
		return "admin/surveys/list";
	}

	/**
	 * Muestra el formulario para crear un nuevo cuestionario.
	 */
	@GetMapping("/create")
	public String showCreateForm(Model model) {
		model.addAttribute("surveyRequest", new CreateSurveyRequest());
		model.addAttribute("pageTitle", "Crear Cuestionario");
		return "admin/surveys/create";
	}

	/**
	 * Procesa la creación de un nuevo cuestionario a partir de los datos del
	 * formulario.
	 *
	 * Las preguntas llegan en arrays paralelos (ids, tipos, textos, opciones,
	 * rangos...). Se recorren en bloque para construir una lista consistente de
	 * SurveyQuestion.
	 */
	@PostMapping("/create")
	public String createSurvey(@RequestParam String title, @RequestParam(required = false) String description,
			@RequestParam String targetType, @RequestParam(required = false) String[] questionIds,
			@RequestParam(required = false) String[] questionTypes,
			@RequestParam(required = false) String[] questionTexts,
			@RequestParam(required = false) String[] questionRequireds,
			@RequestParam(required = false) String[] questionOptions,
			@RequestParam(required = false) String[] questionMinValues,
			@RequestParam(required = false) String[] questionMaxValues, Model model,
			RedirectAttributes redirectAttributes) {

		try {
			// Validar que hay al menos una pregunta
			if (questionIds == null || questionIds.length == 0) {
				model.addAttribute("error", "Debe haber al menos una pregunta");
				model.addAttribute("surveyRequest", new CreateSurveyRequest());
				model.addAttribute("pageTitle", "Crear Cuestionario");
				return "admin/surveys/create";
			}

			// Construcción de la lista de preguntas a partir de los arrays paralelos
			List<SurveyQuestion> questions = new ArrayList<>();
			for (int i = 0; i < questionIds.length; i++) {
				if (questionIds[i] == null || questionIds[i].trim().isEmpty()) {
					continue;
				}

				SurveyQuestion question = new SurveyQuestion();
				question.setId(questionIds[i].trim());

				// Valida que los arrays tengan el tamaño correcto
				if (questionTypes == null || i >= questionTypes.length || questionTypes[i] == null) {
					continue;
				}
				question.setType(questionTypes[i]);
				// Texto de la pregunta
				if (questionTexts == null || i >= questionTexts.length || questionTexts[i] == null) {
					continue;
				}
				question.setQuestion(questionTexts[i].trim());
				// Campo "obligatorio"
				if (questionRequireds != null && i < questionRequireds.length && questionRequireds[i] != null) {
					question.setRequired("true".equals(questionRequireds[i]) || "on".equals(questionRequireds[i]));
				} else {
					question.setRequired(false);
				}
				// Opciones para preguntas de tipo opción múltiple
				if ("MULTIPLE_CHOICE".equals(questionTypes[i]) && questionOptions != null && i < questionOptions.length
						&& questionOptions[i] != null) {
					List<String> options = Arrays.stream(questionOptions[i].split("\n")).map(String::trim)
							.filter(s -> !s.isEmpty()).collect(java.util.stream.Collectors.toList());
					question.setOptions(options);
				}
				// Rango de valores para preguntas de tipo SCALE
				if ("SCALE".equals(questionTypes[i])) {
					try {
						if (questionMinValues != null && i < questionMinValues.length && questionMinValues[i] != null) {
							question.setMinValue(Integer.parseInt(questionMinValues[i]));
						} else {
							question.setMinValue(1);
						}
						if (questionMaxValues != null && i < questionMaxValues.length && questionMaxValues[i] != null) {
							question.setMaxValue(Integer.parseInt(questionMaxValues[i]));
						} else {
							question.setMaxValue(10);
						}
					} catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
						// En caso de error se aplica un rango por defecto
						question.setMinValue(1);
						question.setMaxValue(10);
					}
				}

				questions.add(question);
			}
			// Montar el DTO de creación y delegar en el servicio
			CreateSurveyRequest request = new CreateSurveyRequest();
			request.setTitle(title.trim());
			request.setDescription(description != null ? description.trim() : null);
			request.setTargetType(targetType);
			request.setQuestions(questions);
			request.setActive(true);

			Long adminId = getCurrentUserId();
			SatisfactionSurvey survey = surveyService.createSurvey(request, adminId);
			redirectAttributes.addFlashAttribute("success", "Cuestionario creado correctamente. ID: " + survey.getId());
			return "redirect:/admin/surveys";
		} catch (Exception e) {
			model.addAttribute("error", "Error al crear el cuestionario: " + e.getMessage());
			model.addAttribute("surveyRequest", new CreateSurveyRequest());
			model.addAttribute("pageTitle", "Crear Cuestionario");
			return "admin/surveys/create";
		}
	}

	/**
	 * Muestra el detalle de un cuestionario y sus preguntas.
	 */
	@GetMapping("/{id}")
	public String viewSurvey(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);
			List<SurveyQuestion> questions = surveyService.getSurveyQuestions(id);
			long responseCount = surveyService.getResponseCount(id);

			model.addAttribute("survey", survey);
			model.addAttribute("questions", questions);
			model.addAttribute("responseCount", responseCount);
			model.addAttribute("pageTitle", survey.getTitle());
			return "admin/surveys/view";
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El cuestionario no existe.");
			return "redirect:/admin/surveys";
		}
	}

	/**
	 * Muestra las respuestas, estadísticas y definición de preguntas de un
	 * cuestionario concreto.
	 */
	@GetMapping("/{id}/results")
	public String viewResults(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);
			List<SurveyResponse> responses = surveyService.getSurveyResponses(id);
			Map<String, Object> statistics = surveyService.getSurveyStatistics(id);
			List<SurveyQuestion> questions = surveyService.getSurveyQuestions(id);

			model.addAttribute("survey", survey);
			model.addAttribute("responses", responses);
			model.addAttribute("statistics", statistics);
			model.addAttribute("questions", questions);
			model.addAttribute("pageTitle", "Resultados - " + survey.getTitle());
			return "admin/surveys/results";
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El cuestionario no existe.");
			return "redirect:/admin/surveys";
		}
	}

	/**
	 * Activa o desactiva un cuestionario.
	 */
	@PostMapping("/{id}/toggle-status")
	public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);
			// Cambiar el estado activo/inactivo
			surveyService.updateSurveyStatus(id, !survey.getActive());
			String status = survey.getActive() ? "activado" : "desactivado";
			redirectAttributes.addFlashAttribute("success", "Cuestionario " + status + " correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El cuestionario no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
		}
		return "redirect:/admin/surveys";
	}

	/**
	 * Elimina un cuestionario del sistema.
	 */
	@PostMapping("/{id}/delete")
	public String deleteSurvey(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			surveyService.deleteSurvey(id);
			redirectAttributes.addFlashAttribute("success", "Cuestionario eliminado correctamente.");
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El cuestionario no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al eliminar el cuestionario: " + e.getMessage());
		}
		return "redirect:/admin/surveys";
	}

	/**
	 * Envía invitaciones por email para responder un cuestionario.
	 *
	 * Si se indica targetType, se fuerza ese tipo de destinatario
	 * (CANDIDATE/COMPANY). Si no, se usa el targetType definido en el propio
	 * cuestionario. Si no hay tipo claro, se envía a todos los usuarios excepto
	 * administradores.
	 */
	@PostMapping("/{id}/send-invitations")
	public String sendInvitations(@PathVariable Long id, @RequestParam(required = false) String targetType,
			RedirectAttributes redirectAttributes) {
		try {
			SatisfactionSurvey survey = surveyService.getSurveyById(id);

			// Determina a quién enviar
			String surveyTargetType = targetType != null ? targetType : survey.getTargetType();
			String roleName = null;

			if ("CANDIDATE".equals(surveyTargetType)) {
				roleName = "ROLE_CANDIDATE";
			} else if ("COMPANY".equals(surveyTargetType)) {
				roleName = "ROLE_COMPANY";
			}

			// Obtiene usuarios según el tipo de rol
			List<com.empleaconecta.model.User> usersToNotify = new ArrayList<>();
			if (roleName != null) {
				usersToNotify = userRepository.findByRoleName(roleName);
			} else {
				// Envia a todos los usuarios (excepto admin)
				usersToNotify = userRepository.findAll().stream()
						.filter(user -> user.getRoles().stream().anyMatch(role -> !role.getName().equals("ROLE_ADMIN")))
						.collect(java.util.stream.Collectors.toList());
			}

			// Filtra usuarios que ya respondieron
			List<com.empleaconecta.model.User> usersToEmail = usersToNotify.stream()
					.filter(user -> !surveyService.hasUserResponded(id, user.getId()))
					.collect(java.util.stream.Collectors.toList());

			// Envia emails
			int sentCount = 0;
			String surveyUrl = "http://localhost:8080/surveys/" + id;

			for (com.empleaconecta.model.User user : usersToEmail) {
				try {
					String userName = user.getFirstName() != null ? user.getFirstName() : "Usuario";
					emailService.sendSurveyInvitationEmail(user.getEmail(), userName, survey.getTitle(),
							survey.getDescription(), surveyUrl);
					sentCount++;
				} catch (Exception e) {
					// Loguea y continua con el siguiente usuario si falla uno
					logger.error("Error al enviar invitación a {}: {}", user.getEmail(), e.getMessage());
				}
			}

			redirectAttributes.addFlashAttribute("success",
					String.format("Se enviaron %d invitaciones por email a los usuarios.", sentCount));
		} catch (ResourceNotFoundException e) {
			redirectAttributes.addFlashAttribute("error", "El cuestionario no existe.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Error al enviar invitaciones: " + e.getMessage());
		}
		return "redirect:/admin/surveys/" + id;
	}

	/**
	 * Obtiene el id del usuario autenticado actual desde el contexto de seguridad.
	 */

	private Long getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& authentication.getPrincipal() instanceof UserDetailsImpl) {
			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
			return userDetails.getId();
		}
		return null;
	}
}
