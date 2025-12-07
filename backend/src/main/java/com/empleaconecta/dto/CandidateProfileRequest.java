package com.empleaconecta.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO utilizado para recibir los datos del perfil profesional del candidato.
 * Este objeto se envía desde el frontend cuando el usuario crea o actualiza su
 * perfil.
 */
public class CandidateProfileRequest {

	/** Descripción personal del candidato (máx. 5000 caracteres). */
	@Size(max = 5000, message = "Bio cannot exceed 5000 characters")
	private String bio;

	/** URL del CV almacenado en el sistema. */
	private String cvUrl;

	/** Enlace al perfil de LinkedIn del candidato. */
	@Size(max = 255, message = "LinkedIn URL cannot exceed 255 characters")
	private String linkedinUrl;

	/** Enlace al perfil de GitHub del candidato. */
	@Size(max = 255, message = "GitHub URL cannot exceed 255 characters")
	private String githubUrl;

	/** Enlace al portfolio o sitio web personal del candidato. */
	@Size(max = 255, message = "Portfolio URL cannot exceed 255 characters")
	private String portfolioUrl;

	/** Puesto actual que desempeña o última actividad profesional. */
	@Size(max = 255, message = "Current position cannot exceed 255 characters")
	private String currentPosition;

	/** Años de experiencia profesional. */
	@Min(value = 0, message = "Years of experience must be 0 or greater")
	private Integer yearsOfExperience;

	/** Nivel educativo (ej.: Grado, Máster, Formación Profesional). */
	@Size(max = 100, message = "Education level cannot exceed 100 characters")
	private String educationLevel;

	/** Ciudad o provincia donde reside el candidato. */
	@Size(max = 255, message = "Location cannot exceed 255 characters")
	private String location;

	/** Indica si el candidato está dispuesto a viajar. */
	private Boolean willingToRelocate;

	/** Salario mínimo deseado. */
	@Min(value = 0, message = "Desired salary must be 0 or greater")
	private BigDecimal desiredSalaryMin;

	/** Salario máximo deseado. */
	@Min(value = 0, message = "Desired salary must be 0 or greater")
	private BigDecimal desiredSalaryMax;

	/** Disponibilidad del candidato. */
	@Size(max = 50, message = "Availability cannot exceed 50 characters")
	private String availability;

	/** Lista de IDs de habilidades seleccionadas por el candidato. */
	private List<Long> skillIds;

	/** Constructor vacío requerido */
	public CandidateProfileRequest() {
	}

	// Getters y setters estándar
	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public String getCvUrl() {
		return cvUrl;
	}

	public void setCvUrl(String cvUrl) {
		this.cvUrl = cvUrl;
	}

	public String getLinkedinUrl() {
		return linkedinUrl;
	}

	public void setLinkedinUrl(String linkedinUrl) {
		this.linkedinUrl = linkedinUrl;
	}

	public String getGithubUrl() {
		return githubUrl;
	}

	public void setGithubUrl(String githubUrl) {
		this.githubUrl = githubUrl;
	}

	public String getPortfolioUrl() {
		return portfolioUrl;
	}

	public void setPortfolioUrl(String portfolioUrl) {
		this.portfolioUrl = portfolioUrl;
	}

	public String getCurrentPosition() {
		return currentPosition;
	}

	public void setCurrentPosition(String currentPosition) {
		this.currentPosition = currentPosition;
	}

	public Integer getYearsOfExperience() {
		return yearsOfExperience;
	}

	public void setYearsOfExperience(Integer yearsOfExperience) {
		this.yearsOfExperience = yearsOfExperience;
	}

	public String getEducationLevel() {
		return educationLevel;
	}

	public void setEducationLevel(String educationLevel) {
		this.educationLevel = educationLevel;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public Boolean getWillingToRelocate() {
		return willingToRelocate;
	}

	public void setWillingToRelocate(Boolean willingToRelocate) {
		this.willingToRelocate = willingToRelocate;
	}

	public BigDecimal getDesiredSalaryMin() {
		return desiredSalaryMin;
	}

	public void setDesiredSalaryMin(BigDecimal desiredSalaryMin) {
		this.desiredSalaryMin = desiredSalaryMin;
	}

	public BigDecimal getDesiredSalaryMax() {
		return desiredSalaryMax;
	}

	public void setDesiredSalaryMax(BigDecimal desiredSalaryMax) {
		this.desiredSalaryMax = desiredSalaryMax;
	}

	public String getAvailability() {
		return availability;
	}

	public void setAvailability(String availability) {
		this.availability = availability;
	}

	public List<Long> getSkillIds() {
		return skillIds;
	}

	public void setSkillIds(List<Long> skillIds) {
		this.skillIds = skillIds;
	}
}
