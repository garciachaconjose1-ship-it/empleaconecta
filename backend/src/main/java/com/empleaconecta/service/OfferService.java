package com.empleaconecta.service;

import com.empleaconecta.dto.OfferRequest;
import com.empleaconecta.dto.OfferResponse;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Company;
import com.empleaconecta.model.Offer;
import com.empleaconecta.model.Skill;
import com.empleaconecta.repository.CompanyRepository;
import com.empleaconecta.repository.OfferRepository;
import com.empleaconecta.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OfferService {

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SkillRepository skillRepository;

    public Page<OfferResponse> getAllActiveOffers(Pageable pageable) {
        return offerRepository.findActiveOffers(pageable)
                .map(OfferResponse::fromEntity);
    }

    public Page<OfferResponse> searchOffers(String keyword, Pageable pageable) {
        return offerRepository.searchActiveOffers(keyword, pageable)
                .map(OfferResponse::fromEntity);
    }

    public Page<OfferResponse> searchOffersWithFilters(String keyword, String location, String contractType, Pageable pageable) {
        // Normalizar valores vacíos a null para la consulta
        String normalizedKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String normalizedLocation = (location != null && !location.trim().isEmpty()) ? location.trim() : null;
        String normalizedContractType = (contractType != null && !contractType.trim().isEmpty()) ? contractType.trim() : null;
        
        return offerRepository.findActiveOffersWithFilters(normalizedKeyword, normalizedLocation, normalizedContractType, pageable)
                .map(OfferResponse::fromEntity);
    }

    public OfferResponse getOfferById(Long id) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
        
        offer.incrementViews();
        offerRepository.save(offer);
        
        return OfferResponse.fromEntity(offer);
    }

    public Page<OfferResponse> getOffersByCompany(Long companyId, Pageable pageable) {
        return offerRepository.findByCompanyId(companyId, pageable)
                .map(OfferResponse::fromEntity);
    }

    public Page<OfferResponse> getOffersByCompanyUser(Long userId, Pageable pageable) {
        return offerRepository.findByCompanyUserId(userId, pageable)
                .map(OfferResponse::fromEntity);
    }

    public List<String> getAvailableLocations() {
        return offerRepository.findDistinctActiveLocations();
    }

    public List<String> getAvailableContractTypes() {
        return offerRepository.findDistinctActiveContractTypes();
    }

    public Long countNewOffersToday() {
        return offerRepository.countActiveOffersCreatedToday();
    }

    @Transactional
    public OfferResponse createOffer(OfferRequest request, Long userId) {
        // Verifica que la empresa existe y pertenece al usuario
        Company company = companyRepository.findByIdAndUserId(request.getCompanyId(), userId)
                .orElseThrow(() -> new BadRequestException("Company not found or you don't have permission"));

        Offer offer = new Offer();
        offer.setTitle(request.getTitle());
        offer.setDescription(request.getDescription());
        offer.setRequirements(request.getRequirements());
        offer.setResponsibilities(request.getResponsibilities());
        offer.setBenefits(request.getBenefits());
        offer.setSalaryMin(request.getSalaryMin());
        offer.setSalaryMax(request.getSalaryMax());
        offer.setSalaryCurrency(request.getSalaryCurrency());
        offer.setContractType(request.getContractType());
        offer.setWorkMode(request.getWorkMode());
        offer.setLocation(request.getLocation());
        offer.setExperienceRequired(request.getExperienceRequired());
        offer.setEducationRequired(request.getEducationRequired());
        offer.setCompany(company);
        offer.setStatus(request.getStatus());
        offer.setVacancies(request.getVacancies());
        offer.setExpiresAt(request.getExpiresAt());

        // Añade habilidades
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            Set<Skill> skills = new HashSet<>();
            for (Long skillId : request.getSkillIds()) {
                Skill skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));
                skills.add(skill);
            }
            offer.setSkills(skills);
        }

        Offer savedOffer = offerRepository.save(offer);
        return OfferResponse.fromEntity(savedOffer);
    }

    @Transactional
    public OfferResponse updateOffer(Long id, OfferRequest request, Long userId) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));

        // Verifica que la empresa pertenece al usuario
        if (!offer.getCompany().getUser().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to update this offer");
        }

        offer.setTitle(request.getTitle());
        offer.setDescription(request.getDescription());
        offer.setRequirements(request.getRequirements());
        offer.setResponsibilities(request.getResponsibilities());
        offer.setBenefits(request.getBenefits());
        offer.setSalaryMin(request.getSalaryMin());
        offer.setSalaryMax(request.getSalaryMax());
        offer.setSalaryCurrency(request.getSalaryCurrency());
        offer.setContractType(request.getContractType());
        offer.setWorkMode(request.getWorkMode());
        offer.setLocation(request.getLocation());
        offer.setExperienceRequired(request.getExperienceRequired());
        offer.setEducationRequired(request.getEducationRequired());
        offer.setStatus(request.getStatus());
        offer.setVacancies(request.getVacancies());
        offer.setExpiresAt(request.getExpiresAt());

        // Actualiza habilidades
        if (request.getSkillIds() != null) {
            Set<Skill> skills = new HashSet<>();
            for (Long skillId : request.getSkillIds()) {
                Skill skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));
                skills.add(skill);
            }
            offer.setSkills(skills);
        }

        Offer updatedOffer = offerRepository.save(offer);
        return OfferResponse.fromEntity(updatedOffer);
    }

    @Transactional
    public void deleteOffer(Long id, Long userId) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));

        // Verifica que la empresa pertenece al usuario
        if (!offer.getCompany().getUser().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to delete this offer");
        }

        offerRepository.delete(offer);
    }

    // Métodos para administradores (sin verificación de permisos de usuario)
    
    public Page<Offer> getAllOffers(Pageable pageable) {
        return offerRepository.findAll(pageable);
    }

    public Page<Offer> getOffersByStatus(String status, Pageable pageable) {
        return offerRepository.findByStatus(status, pageable);
    }

    public Page<Offer> searchAllOffers(String keyword, String status, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        String normalizedStatus = (status != null && !status.trim().isEmpty()) ? status.trim() : null;
        return offerRepository.searchAllOffers(normalizedKeyword, normalizedStatus, pageable);
    }

    public Offer getOfferEntityById(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
    }

    @Transactional
    public void updateOfferStatus(Long id, String status) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
        offer.setStatus(status);
        if ("PUBLISHED".equals(status) && offer.getPublishedAt() == null) {
            offer.setPublishedAt(java.time.LocalDateTime.now());
        }
        offerRepository.save(offer);
    }

    @Transactional
    public void deleteOffer(Long id) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", id));
        offerRepository.delete(offer);
    }
}

