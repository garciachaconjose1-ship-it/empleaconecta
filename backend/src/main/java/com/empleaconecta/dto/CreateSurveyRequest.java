package com.empleaconecta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * DTO utilizado para crear un nuevo cuestionario de satisfacción desde el panel
 * de administrador. Incluye validaciones básicas para garantizar que el
 * formulario tenga título, tipo de destino y al menos una pregunta válida antes
 * de ser procesado.
 */
public class CreateSurveyRequest {
	
	/** Título del cuestionario, obligatorio y con límite de longitud. */
	@NotBlank(message = "El título es requerido")
	@Size(max = 200, message = "El título no puede exceder 200 caracteres")
	private String title;

	/** Descripción opcional del cuestionario, visible para los usuarios */
	private String description;

	/**
	 * Tipo de usuario objetivo: CANDIDATE, COMPANY o ALL. Define a qué grupo se
	 * enviarán invitaciones o quiénes pueden responder.
	 */
	@NotBlank(message = "El tipo de usuario objetivo es requerido")
	private String targetType;

	/**
	 * Lista de preguntas que componen el cuestionario. Debe incluir al menos una
	 * para que el cuestionario sea válido.
	 */
	@NotNull(message = "Las preguntas son requeridas")
	@Size(min = 1, message = "Debe haber al menos una pregunta")
	private List<SurveyQuestion> questions;

	/** Estado inicial del cuestionario: activo por defecto. */
	private Boolean active = true;

	/** Constructor vacío */
	public CreateSurveyRequest() {
	}

	// Getters y setters estándar
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getTargetType() {
		return targetType;
	}

	public void setTargetType(String targetType) {
		this.targetType = targetType;
	}

	public List<SurveyQuestion> getQuestions() {
		return questions;
	}

	public void setQuestions(List<SurveyQuestion> questions) {
		this.questions = questions;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
}
