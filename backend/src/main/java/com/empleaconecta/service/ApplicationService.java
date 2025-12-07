package com.empleaconecta.service;

import com.empleaconecta.dto.ApplicationRequest;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Application;
import com.empleaconecta.model.Offer;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.ApplicationRepository;
import com.empleaconecta.repository.OfferRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public Page<Application> getMyApplications(Long userId, Pageable pageable) {
        return applicationRepository.findByUserId(userId, pageable);
    }

    public Page<Application> getApplicationsByOffer(Long offerId, Pageable pageable) {
        return applicationRepository.findByOfferId(offerId, pageable);
    }

    public Page<Application> getApplicationsByCompanyUser(Long userId, Pageable pageable) {
        return applicationRepository.findByCompanyUserId(userId, pageable);
    }
    
    public long countApplicationsByCompanyUser(Long userId) {
        return applicationRepository.countByCompanyUserId(userId);
    }

    @Transactional
    public Application applyToOffer(ApplicationRequest request, Long userId) {
        // Verifica que la oferta existe
        Offer offer = offerRepository.findById(request.getOfferId())
                .orElseThrow(() -> new ResourceNotFoundException("Offer", "id", request.getOfferId()));

        // Verifica que el usuario no ha aplicado ya
        if (applicationRepository.existsByUserIdAndOfferId(userId, request.getOfferId())) {
            throw new BadRequestException("You have already applied to this offer");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Application application = new Application();
        application.setUser(user);
        application.setOffer(offer);
        application.setCoverLetter(request.getCoverLetter());
        application.setCvUrl(request.getCvUrl());
        application.setStatus("APPLIED");

        // Incrementa contador de aplicaciones en la oferta
        offer.incrementApplications();
        offerRepository.save(offer);

        Application savedApplication = applicationRepository.save(application);

        // Envia notificación por email a la empresa
        try {
            User companyUser = offer.getCompany().getUser();
            String candidateName = user.getFirstName() + " " + user.getLastName();
            String companyName = offer.getCompany().getName();
            emailService.sendApplicationNotificationEmail(
                    companyUser.getEmail(),
                    candidateName,
                    offer.getTitle(),
                    companyName
            );
        } catch (Exception e) {
        }

        return savedApplication;
    }

    @Transactional
    public Application updateApplicationStatus(Long applicationId, String status, Long userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        // Verifica permisos (el dueño de la empresa puede cambiar el estado)
        if (!application.getOffer().getCompany().getUser().getId().equals(userId)) {
            throw new BadRequestException("You don't have permission to update this application");
        }

        String oldStatus = application.getStatus();
        application.setStatus(status);
        Application savedApplication = applicationRepository.save(application);

        // Envia notificación por email al candidato si el estado cambió
        if (!oldStatus.equals(status)) {
            try {
                User candidate = application.getUser();
                String candidateName = candidate.getFirstName() + " " + candidate.getLastName();
                emailService.sendApplicationStatusUpdateEmail(
                        candidate.getEmail(),
                        candidateName,
                        application.getOffer().getTitle(),
                        status
                );
            } catch (Exception e) {

            }
        }

        return savedApplication;
    }
}

