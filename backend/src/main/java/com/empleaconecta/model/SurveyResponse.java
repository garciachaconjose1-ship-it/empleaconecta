package com.empleaconecta.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad que representa una respuesta individual a una encuesta de
 * satisfacción.
 *
 */
@Entity
@Table(name = "survey_responses")
public class SurveyResponse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "survey_id", nullable = false)
	private SatisfactionSurvey survey;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user; // Opcional: puede ser anónimo

	@Column(name = "responses", nullable = false, columnDefinition = "TEXT")
	private String responses; // JSON string con las respuestas

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public SurveyResponse() {
	}

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public SatisfactionSurvey getSurvey() {
		return survey;
	}

	public void setSurvey(SatisfactionSurvey survey) {
		this.survey = survey;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getResponses() {
		return responses;
	}

	public void setResponses(String responses) {
		this.responses = responses;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
