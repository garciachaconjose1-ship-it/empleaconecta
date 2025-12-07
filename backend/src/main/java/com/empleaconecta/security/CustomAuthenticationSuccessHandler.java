package com.empleaconecta.security;

import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class CustomAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    public CustomAuthenticationSuccessHandler() {
        // Configurar la URL por defecto
        setDefaultTargetUrl("/dashboard");
        setAlwaysUseDefaultTargetUrl(true);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        
        // Obtiene el nombre del usuario desde UserDetailsImpl
        String firstName = "Usuario";
        if (authentication.getPrincipal() instanceof UserDetailsImpl) {
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            firstName = userDetails.getFirstName() != null ? userDetails.getFirstName() : "Usuario";
        }
        
        // Verifica si el email está verificado
        String userEmail = authentication.getName();
        Optional<User> userOpt = userRepository.findByEmail(userEmail);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Boolean emailVerified = user.getEmailVerified();
            
            // Si el email no está verificado, redirige a la página de verificación obligatoria
            if (emailVerified == null || !emailVerified) {
                // Agregar mensaje flash para mostrar solo una vez después del login
                if (request.getSession(false) == null) {
                    request.getSession(true);
                }
                request.getSession().setAttribute("loginSuccess", true);
                request.getSession().setAttribute("userFirstName", firstName);
                request.getSession().setAttribute("emailNotVerified", true);
                
                // Redirigir a página de verificación obligatoria
                response.sendRedirect("/auth/verify-email-required");
                return;
            }
        }
        
        // Agrega mensaje flash para mostrar solo una vez después del login
        // Usa getSession(true) para asegurar que la sesión existe
        if (request.getSession(false) == null) {
            request.getSession(true);
        }
        request.getSession().setAttribute("loginSuccess", true);
        request.getSession().setAttribute("welcomeMessage", "¡Bienvenido de nuevo a EmpleaConecta!");
        request.getSession().setAttribute("userFirstName", firstName);
        
        super.onAuthenticationSuccess(request, response, authentication);
    }
}

