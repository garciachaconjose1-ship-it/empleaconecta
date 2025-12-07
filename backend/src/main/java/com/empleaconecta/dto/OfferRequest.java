package com.empleaconecta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

/**
 * DTO utilizado para la creación o edición de ofertas de empleo.
 * Contiene todos los datos que el cliente envía a la API para registrar
 * una nueva oferta en el sistema.
 */
public class OfferRequest {
    
	/** Título de la oferta. Obligatorio. */
    @NotBlank(message = "Title is required")
    private String title;
    
    /** Descripción completa del puesto. Obligatoria. */
    @NotBlank(message = "Description is required")
    private String description;
    
    /** Lista de requisitos deseados para el puesto. */
    private String requirements;
    
    /** Responsabilidades principales asociadas al puesto. */
    private String responsibilities;
    
    /** Beneficios ofrecidos por la empresa. */
    private String benefits;
    
    /** Salario mínimo ofrecido (opcional). */
    private BigDecimal salaryMin;
    
    /** Salario máximo ofrecido (opcional). */
    private BigDecimal salaryMax;
    
    /** Moneda del salario. Valor por defecto: EUR. */
    private String salaryCurrency = "EUR";
    
    /** Tipo de contrato (indefinido, temporal, prácticas…). */
    private String contractType;
    
    /** Modalidad de trabajo: presencial, teletrabajo o híbrido. */
    private String workMode;
    
    /** Ubicación principal del puesto. */
    private String location;
    
    /** Experiencia mínima. */
    private String experienceRequired;
    
    /** Nivel educativo. */
    private String educationRequired;
    
    /** ID de la empresa que crea la oferta. Obligatorio. */
    @NotNull(message = "Company ID is required")
    private Long companyId;
    
    /** Estado inicial de la oferta (por defecto PUBLISHED). */
    private String status = "PUBLISHED";
    
    /** Número de vacantes disponibles. Por defecto: 1. */
    private Integer vacancies = 1;
    
    /** Fecha de expiración de la oferta. */
    private LocalDateTime expiresAt;
    
    /** Conjunto de IDs de habilidades asociadas a la oferta. */
    private Set<Long> skillIds;

    /** Constructor vacío requerido por frameworks de des/serialización. */
    public OfferRequest() {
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

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public String getResponsibilities() {
        return responsibilities;
    }

    public void setResponsibilities(String responsibilities) {
        this.responsibilities = responsibilities;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public BigDecimal getSalaryMin() {
        return salaryMin;
    }

    public void setSalaryMin(BigDecimal salaryMin) {
        this.salaryMin = salaryMin;
    }

    public BigDecimal getSalaryMax() {
        return salaryMax;
    }

    public void setSalaryMax(BigDecimal salaryMax) {
        this.salaryMax = salaryMax;
    }

    public String getSalaryCurrency() {
        return salaryCurrency;
    }

    public void setSalaryCurrency(String salaryCurrency) {
        this.salaryCurrency = salaryCurrency;
    }

    public String getContractType() {
        return contractType;
    }

    public void setContractType(String contractType) {
        this.contractType = contractType;
    }

    public String getWorkMode() {
        return workMode;
    }

    public void setWorkMode(String workMode) {
        this.workMode = workMode;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getExperienceRequired() {
        return experienceRequired;
    }

    public void setExperienceRequired(String experienceRequired) {
        this.experienceRequired = experienceRequired;
    }

    public String getEducationRequired() {
        return educationRequired;
    }

    public void setEducationRequired(String educationRequired) {
        this.educationRequired = educationRequired;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getVacancies() {
        return vacancies;
    }

    public void setVacancies(Integer vacancies) {
        this.vacancies = vacancies;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Set<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(Set<Long> skillIds) {
        this.skillIds = skillIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OfferRequest that = (OfferRequest) o;
        return Objects.equals(title, that.title) && Objects.equals(description, that.description) && Objects.equals(companyId, that.companyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, description, companyId);
    }
}
