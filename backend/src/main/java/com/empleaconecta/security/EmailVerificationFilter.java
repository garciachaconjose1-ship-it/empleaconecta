package com.empleaconecta.security;

import com.empleaconecta.model.User;
import com.empleaconecta.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class EmailVerificationFilter extends OncePerRequestFilter {

    @Autowired
    private UserRepository userRepository;

    // Rutas que no requieren verificación de email
    private static final String[] PUBLIC_PATHS = {
        "/auth/login",
        "/auth/register",
        "/auth/logout",
        "/auth/logout-success",
        "/auth/verify-email",
        "/auth/verify-email-required",
        "/auth/resend-verification",
        "/auth/forgot-password",
        "/auth/reset-password",
        "/",
        "/offers",
        "/about",
        "/contact",
        "/error",
        "/css/",
        "/js/",
        "/images/",
        "/static/",
        "/data/",
        "/api/"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Permite rutas públicas y de verificación
        if (isPublicPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Verifica si el usuario está autenticado
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            
            // Obtenien el usuario de la base de datos
            String userEmail = authentication.getName();
            Optional<User> userOpt = userRepository.findByEmail(userEmail);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Boolean emailVerified = user.getEmailVerified();
                
                // Si el email no está verificado, redirigie a página de verificación
                if (emailVerified == null || !emailVerified) {
                    // No redirige si ya está en páginas de verificación
                    if (!requestPath.equals("/auth/verify-email") && 
                        !requestPath.equals("/auth/verify-email-required") &&
                        !requestPath.equals("/auth/resend-verification")) {
                        response.sendRedirect("/auth/verify-email-required");
                        return;
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                return true;
            }
        }
        return false;
    }
}

