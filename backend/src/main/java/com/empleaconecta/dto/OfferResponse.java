package com.empleaconecta.dto;

import com.empleaconecta.model.Offer;
import com.empleaconecta.model.Skill;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO de salida para representar una oferta completa hacia el cliente.
 * Incluye tanto los datos propios de la oferta como información adicional
 * de la empresa y estadísticas (visitas, número de candidatos, etc.).
 */
public class OfferResponse {
    
	
    private Long id;
    private String title;
    private String description;
    private String requirements;        //Requisitos formativos o técnicos.
    private String responsibilities;
    private String benefits;
    private String videoUrl;		    // Video promocional 
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;      //Moneda del salario.
    private String contractType;
    private String workMode;    	    // Modalidad del trabajo: teletrabajo, presencial o híbrido.
    private String location;
    private String experienceRequired;
    private String educationRequired;
    private String status;    			 //Estado de la oferta
    private Integer vacancies;  
    private Integer viewsCount;			 //Número de visualizaciones realizadas por los usuarios.
    private Integer applicationsCount;   // Número total de postulaciones recibidas.
    private LocalDateTime expiresAt;	 // Fecha de expiración de la oferta. 
    private LocalDateTime createdAt;	 //Fecha en la que la oferta fue creada la oferta.
    private LocalDateTime publishedAt; 	 //Fecha de publicación efectiva. 
    private Long companyId;				 // ID de la empresa que publica la oferta.
    private String companyName;			 //Nombre de la empresa. 
    private String companyLogo;
    
    private Set<String> skills;		     //Conjunto de nombres de habilidades requeridas.

    public OfferResponse() {
    }

    public static OfferResponse fromEntity(Offer offer) {
    	// Datos principales de la oferta
        OfferResponse response = new OfferResponse();
        response.setId(offer.getId());
        response.setTitle(offer.getTitle());
        response.setDescription(offer.getDescription());
        response.setRequirements(offer.getRequirements());
        response.setResponsibilities(offer.getResponsibilities());
        response.setBenefits(offer.getBenefits());
        // El video viene de la empresa, no de la oferta
        if (offer.getCompany() != null && offer.getCompany().getVideoUrl() != null) {
            response.setVideoUrl(offer.getCompany().getVideoUrl());
        }
        response.setSalaryMin(offer.getSalaryMin());
        response.setSalaryMax(offer.getSalaryMax());
        response.setSalaryCurrency(offer.getSalaryCurrency());
        response.setContractType(offer.getContractType());
        response.setWorkMode(offer.getWorkMode());
        response.setLocation(offer.getLocation());
        response.setExperienceRequired(offer.getExperienceRequired());
        response.setEducationRequired(offer.getEducationRequired());
        response.setStatus(offer.getStatus());
        response.setVacancies(offer.getVacancies());
        response.setViewsCount(offer.getViewsCount());
        response.setApplicationsCount(offer.getApplicationsCount());
        response.setExpiresAt(offer.getExpiresAt());
        response.setCreatedAt(offer.getCreatedAt());
        response.setPublishedAt(offer.getPublishedAt());
        // Información de la empresa	
        if (offer.getCompany() != null) {
            response.setCompanyId(offer.getCompany().getId());
            response.setCompanyName(offer.getCompany().getName());
            response.setCompanyLogo(offer.getCompany().getLogoUrl());
        }
        
        // Habilidades asociadas
        if (offer.getSkills() != null) {
            response.setSkills(offer.getSkills().stream()
                .map(Skill::getName)
                .collect(Collectors.toSet()));
        }
        
        return response;
    }
    
    // Getters y setters estándar

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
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

    public Integer getViewsCount() {
        return viewsCount;
    }

    public void setViewsCount(Integer viewsCount) {
        this.viewsCount = viewsCount;
    }

    public Integer getApplicationsCount() {
        return applicationsCount;
    }

    public void setApplicationsCount(Integer applicationsCount) {
        this.applicationsCount = applicationsCount;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyLogo() {
        return companyLogo;
    }

    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public void setSkills(Set<String> skills) {
        this.skills = skills;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OfferResponse that = (OfferResponse) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
