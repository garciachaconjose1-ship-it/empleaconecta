package com.empleaconecta.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.from}")
    private String fromEmail;

    /**
     * Envía un email simple (texto plano)
     */
    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, false);

            mailSender.send(message);
            logger.info("Email enviado exitosamente a: {}", to);
        } catch (MailException | MessagingException e) {
            logger.error("Error al enviar email a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al enviar email: " + e.getMessage(), e);
        }
    }

    /**
     * Envía un email HTML usando plantilla Thymeleaf
     */
    public void sendHtmlEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Contexto para Thymeleaf
            Context context = new Context();
            if (variables != null) {
                variables.forEach(context::setVariable);
            }

            // Renderiza plantilla HTML
            String htmlContent = templateEngine.process("emails/" + templateName, context);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            logger.info("Email HTML enviado exitosamente a: {}", to);
        } catch (MailException | MessagingException e) {
            logger.error("Error al enviar email HTML a {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Error al enviar email: " + e.getMessage(), e);
        }
    }

    /**
     * Envía email de recuperación de contraseña
     */
    public void sendPasswordResetEmail(String to, String resetToken, String userName) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "resetUrl", "http://localhost:8080/auth/reset-password?token=" + resetToken,
            "resetToken", resetToken
        );
        sendHtmlEmail(to, "Recuperación de Contraseña - EmpleaConecta", "password-reset", variables);
    }

    /**
     * Envía email de bienvenida
     */
    public void sendWelcomeEmail(String to, String userName) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "loginUrl", "http://localhost:8080/auth/login"
        );
        sendHtmlEmail(to, "¡Bienvenido a EmpleaConecta!", "welcome", variables);
    }

    /**
     * Envía notificación de nueva postulación
     */
    public void sendApplicationNotificationEmail(String to, String candidateName, String offerTitle, String companyName) {
        Map<String, Object> variables = Map.of(
            "companyName", companyName,
            "candidateName", candidateName,
            "offerTitle", offerTitle,
            "dashboardUrl", "http://localhost:8080/dashboard"
        );
        sendHtmlEmail(to, "Nueva Postulación Recibida - " + offerTitle, "new-application", variables);
    }

    /**
     * Envía notificación de cambio de estado de postulación
     */
    public void sendApplicationStatusUpdateEmail(String to, String candidateName, String offerTitle, String status) {
        Map<String, Object> variables = Map.of(
            "candidateName", candidateName,
            "offerTitle", offerTitle,
            "status", status,
            "dashboardUrl", "http://localhost:8080/dashboard"
        );
        sendHtmlEmail(to, "Actualización de tu Postulación - " + offerTitle, "application-status-update", variables);
    }

    /**
     * Envía email de verificación de correo electrónico
     */
    public void sendVerificationEmail(String to, String verificationToken, String userName) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "verificationUrl", "http://localhost:8080/auth/verify-email?token=" + verificationToken,
            "verificationToken", verificationToken
        );
        sendHtmlEmail(to, "Verifica tu correo electrónico - EmpleaConecta", "email-verification", variables);
    }

    /**
     * Envía email de confirmación de formulario de contacto
     */
    public void sendContactFormConfirmationEmail(String to, String userName, String subject) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "subject", subject != null ? subject : "Tu consulta",
            "contactUrl", "http://localhost:8080/contact"
        );
        sendHtmlEmail(to, "Confirmación de recepción - EmpleaConecta", "contact-form-confirmation", variables);
    }

    /**
     * Envía email de respuesta del administrador a un formulario de contacto
     */
    public void sendContactFormResponseEmail(String to, String userName, String originalSubject, String responseMessage) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "originalSubject", originalSubject != null ? originalSubject : "Tu consulta",
            "responseMessage", responseMessage != null ? responseMessage : "",
            "contactUrl", "http://localhost:8080/contact"
        );
        sendHtmlEmail(to, "Respuesta a tu consulta - EmpleaConecta", "contact-form-response", variables);
    }

    /**
     * Envía email de invitación a participar en un cuestionario de satisfacción
     */
    public void sendSurveyInvitationEmail(String to, String userName, String surveyTitle, String surveyDescription, String surveyUrl) {
        Map<String, Object> variables = Map.of(
            "userName", userName != null ? userName : "Usuario",
            "surveyTitle", surveyTitle != null ? surveyTitle : "Cuestionario de Satisfacción",
            "surveyDescription", surveyDescription != null ? surveyDescription : "",
            "surveyUrl", surveyUrl != null ? surveyUrl : "http://localhost:8080/surveys"
        );
        sendHtmlEmail(to, "Invitación a Cuestionario de Satisfacción - EmpleaConecta", "survey-invitation", variables);
    }
}

