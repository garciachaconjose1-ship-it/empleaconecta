package com.empleaconecta.service;

import com.empleaconecta.model.EmailVerificationToken;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.EmailVerificationTokenRepository;
import com.empleaconecta.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class EmailVerificationService {

    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationService.class);

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    /**
     * Genera un token de verificación para un usuario
     */
    @Transactional
    public EmailVerificationToken generateVerificationToken(User user) {
        // Eliminar tokens anteriores del usuario si existen
        Optional<EmailVerificationToken> existingToken = tokenRepository.findByUser(user);
        if (existingToken.isPresent()) {
            tokenRepository.delete(existingToken.get());
        }

        // Crear nuevo token
        EmailVerificationToken token = new EmailVerificationToken(user);
        EmailVerificationToken savedToken = tokenRepository.save(token);

        logger.info("Token de verificación generado para usuario: {}", user.getEmail());

        return savedToken;
    }

    /**
     * Verifica el token y marca el email como verificado
     */
    @Transactional
    public boolean verifyToken(String tokenString) {
        Optional<EmailVerificationToken> tokenOpt = tokenRepository.findByToken(tokenString);

        if (tokenOpt.isEmpty()) {
            logger.warn("Token de verificación no encontrado: {}", tokenString);
            return false;
        }

        EmailVerificationToken token = tokenOpt.get();

        // Verifica si el token ya fue usado
        if (token.getUsed()) {
            logger.warn("Token de verificación ya fue usado: {}", tokenString);
            return false;
        }

        // Verifica si el token expiró
        if (token.isExpired()) {
            logger.warn("Token de verificación expirado: {}", tokenString);
            return false;
        }

        // Marca el email como verificado
        User user = token.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        // Marca el token como usado
        token.setUsed(true);
        tokenRepository.save(token);

        logger.info("Email verificado exitosamente para usuario: {}", user.getEmail());

        return true;
    }

    /**
     * Reenvía el email de verificación
     */
    @Transactional
    public boolean resendVerificationEmail(String userEmail) {
        Optional<User> userOpt = userRepository.findByEmail(userEmail);

        if (userOpt.isEmpty()) {
            logger.warn("Usuario no encontrado para reenvío de verificación: {}", userEmail);
            return false;
        }

        User user = userOpt.get();

        // Si ya está verificado, no es necesario reenviar
        if (user.getEmailVerified() != null && user.getEmailVerified()) {
            logger.info("Usuario ya tiene email verificado: {}", userEmail);
            return false;
        }

        // Genera nuevo token
        EmailVerificationToken token = generateVerificationToken(user);

        // Envia email de verificación
        try {
            String userName = user.getFirstName() != null ? user.getFirstName() : "Usuario";
            emailService.sendVerificationEmail(user.getEmail(), token.getToken(), userName);
            logger.info("Email de verificación reenviado a: {}", userEmail);
            return true;
        } catch (Exception e) {
            logger.error("Error al reenviar email de verificación a {}: {}", userEmail, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Limpia tokens expirados (puede ser llamado por un job programado)
     */
    @Transactional
    public void cleanExpiredTokens() {
        Iterable<EmailVerificationToken> tokens = tokenRepository.findAll();
        int deleted = 0;
        
        for (EmailVerificationToken token : tokens) {
            if (token.isExpired() || token.getUsed()) {
                tokenRepository.delete(token);
                deleted++;
            }
        }
        
        if (deleted > 0) {
            logger.info("Se eliminaron {} tokens de verificación expirados o usados", deleted);
        }
    }
}

