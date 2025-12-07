package com.empleaconecta.service;

import com.empleaconecta.dto.ContactFormRequest;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.ContactForm;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.ContactFormRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ContactFormService {

    @Autowired
    private ContactFormRepository contactFormRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Transactional
    public ContactForm submitContactForm(ContactFormRequest request, Long userId) {
        // Valida tipo
        if (!isValidType(request.getType())) {
            throw new BadRequestException("Tipo de contacto inválido. Debe ser: CANDIDATE, COMPANY o ANONYMOUS");
        }

        // Crea formulario de contacto
        ContactForm contactForm = new ContactForm();
        contactForm.setName(request.getName().trim());
        contactForm.setEmail(request.getEmail().toLowerCase().trim());
        contactForm.setType(request.getType().toUpperCase());
        contactForm.setSubject(request.getSubject().trim());
        contactForm.setMessage(request.getMessage().trim());
        contactForm.setStatus("PENDING");

        // Si el usuario está autenticado, asociarlo
        if (userId != null) {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                contactForm.setUser(userOpt.get());
            }
        }

        ContactForm savedForm = contactFormRepository.save(contactForm);

        // Envia email de confirmación al usuario
        try {
            emailService.sendContactFormConfirmationEmail(
                savedForm.getEmail(),
                savedForm.getName(),
                savedForm.getSubject()
            );
        } catch (Exception e) {
            // No fallar el envío si falla el email, solo loguear
            // El formulario ya se guardó
        }

        return savedForm;
    }

    public Page<ContactForm> getAllContactForms(Pageable pageable) {
        return contactFormRepository.findAll(pageable);
    }

    public Page<ContactForm> getContactFormsByStatus(String status, Pageable pageable) {
        return contactFormRepository.findByStatus(status, pageable);
    }

    public Page<ContactForm> getContactFormsByType(String type, Pageable pageable) {
        return contactFormRepository.findByType(type, pageable);
    }

    public Page<ContactForm> getContactFormsByStatusAndType(String status, String type, Pageable pageable) {
        return contactFormRepository.findByStatusAndType(status, type, pageable);
    }

    public ContactForm getContactFormById(Long id) {
        return contactFormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContactForm", "id", id));
    }

    @Transactional
    public ContactForm updateContactFormStatus(Long id, String status, String adminNotes) {
        ContactForm contactForm = getContactFormById(id);

        if (!isValidStatus(status)) {
            throw new BadRequestException("Estado inválido. Debe ser: PENDING, READ, RESPONDED o ARCHIVED");
        }

        contactForm.setStatus(status);
        
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            contactForm.setAdminNotes(adminNotes.trim());
        }

        if ("RESPONDED".equals(status)) {
            contactForm.setRespondedAt(LocalDateTime.now());
        }

        return contactFormRepository.save(contactForm);
    }

    @Transactional
    public ContactForm respondToContactForm(Long id, String responseMessage, String adminNotes) {
        ContactForm contactForm = getContactFormById(id);
        
        if (responseMessage == null || responseMessage.trim().isEmpty()) {
            throw new BadRequestException("El mensaje de respuesta no puede estar vacío");
        }

        // Actualiza estado a RESPONDED
        contactForm.setStatus("RESPONDED");
        contactForm.setRespondedAt(LocalDateTime.now());
        
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            contactForm.setAdminNotes(adminNotes.trim());
        }

        ContactForm savedForm = contactFormRepository.save(contactForm);

        // Envia email de respuesta al usuario
        try {
            emailService.sendContactFormResponseEmail(
                savedForm.getEmail(),
                savedForm.getName(),
                savedForm.getSubject(),
                responseMessage.trim()
            );
        } catch (Exception e) {
            // Log el error pero no fallar la operación
            // El estado ya se actualizó
        }

        return savedForm;
    }

    @Transactional
    public void deleteContactForm(Long id) {
        ContactForm contactForm = getContactFormById(id);
        contactFormRepository.delete(contactForm);
    }

    public long countByStatus(String status) {
        return contactFormRepository.countByStatus(status);
    }

    public long countByType(String type) {
        return contactFormRepository.countByType(type);
    }

    private boolean isValidType(String type) {
        return type != null && (
            type.equalsIgnoreCase("CANDIDATE") ||
            type.equalsIgnoreCase("COMPANY") ||
            type.equalsIgnoreCase("ANONYMOUS")
        );
    }

    private boolean isValidStatus(String status) {
        return status != null && (
            status.equalsIgnoreCase("PENDING") ||
            status.equalsIgnoreCase("READ") ||
            status.equalsIgnoreCase("RESPONDED") ||
            status.equalsIgnoreCase("ARCHIVED")
        );
    }
}

