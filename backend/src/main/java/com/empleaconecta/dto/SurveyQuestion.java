package com.empleaconecta.dto;

import java.util.List;

/**
 * DTO que representa una pregunta dentro de un cuestionario de satisfacción.
 *
 * Este objeto no se almacena directamente en la base de datos, sino que forma
 * parte del DTO CreateSurveyRequest y del proceso dinámico de construcción del
 * formulario de encuestas en el panel de administración.
 *
 * Soporta varios tipos de preguntas: 
 * - TEXT: respuesta libre 
 * - MULTIPLE_CHOICE: Selección entre varias opciones 
 * - SCALE: valores numéricos (ej. 1 a 10) 
 * - YES_NO: respuesta binaria
 *
 * Permite definir campos opcionales según el tipo de pregunta: 
 * - options: Usado solo para MULTIPLE_CHOICE 
 * - minValue / maxValue: Usados solo para SCALE
 */
public class SurveyQuestion {

	/** Identificador único de la pregunta dentro del cuestionario */
	private String id;

	/** Tipo de pregunta (TEXT, MULTIPLE_CHOICE, SCALE, YES_NO) */
	private String type;

	/** Enunciado de la pregunta mostrado al usuario */
	private String question;

	/** Lista de opciones válida solo para preguntas MULTIPLE_CHOICE */
	private List<String> options;

	/** Valor mínimo permitido (solo para preguntas SCALE) */
	private Integer minValue;

	/** Valor máximo permitido (solo para preguntas SCALE) */

	private Integer maxValue;

	/** Indica si responder a la pregunta es obligatorio */
	private Boolean required;

	/** Constructor vacío */
	public SurveyQuestion() {
	}

	public SurveyQuestion(String id, String type, String question, Boolean required) {
		this.id = id;
		this.type = type;
		this.question = question;
		this.required = required;
	}

	// Getters y Setters
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public List<String> getOptions() {
		return options;
	}

	public void setOptions(List<String> options) {
		this.options = options;
	}

	public Integer getMinValue() {
		return minValue;
	}

	public void setMinValue(Integer minValue) {
		this.minValue = minValue;
	}

	public Integer getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(Integer maxValue) {
		this.maxValue = maxValue;
	}

	public Boolean getRequired() {
		return required;
	}

	public void setRequired(Boolean required) {
		this.required = required;
	}
}
