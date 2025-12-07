package com.empleaconecta.service;

import com.empleaconecta.dto.AuthResponse;
import com.empleaconecta.dto.LoginRequest;
import com.empleaconecta.dto.RegisterRequest;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.model.Role;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.RoleRepository;
import com.empleaconecta.repository.UserRepository;
import com.empleaconecta.security.JwtUtils;
import com.empleaconecta.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailVerificationService emailVerificationService;

    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Set<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toSet());

        return new AuthResponse(
                jwt,
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getFirstName(),
                userDetails.getLastName(),
                roles
        );
    }

    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        // Validaciones adicionales
        validateRegistrationRequest(registerRequest);

        // Valida que el email no existe
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("El email ya está en uso");
        }

        // Crea usuario
        User user = new User();
        user.setEmail(registerRequest.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName().trim());
        user.setLastName(registerRequest.getLastName().trim());
        user.setPhone(registerRequest.getPhone() != null ? registerRequest.getPhone().trim() : null);
        user.setEnabled(true);

        // Asigna rol
        Set<Role> roles = new HashSet<>();
        String roleName = "ROLE_" + registerRequest.getRole().toUpperCase();
        
        Role userRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> new BadRequestException("Rol inválido: " + registerRequest.getRole()));
        
        roles.add(userRole);
        user.setRoles(roles);

        // Guarda usuario (emailVerified ya está en false por defecto)
        User savedUser = userRepository.save(user);

        // Genera token de verificación de email
        try {
            var verificationToken = emailVerificationService.generateVerificationToken(savedUser);
            String userName = savedUser.getFirstName() != null ? savedUser.getFirstName() : "Usuario";
            emailService.sendVerificationEmail(savedUser.getEmail(), verificationToken.getToken(), userName);
        } catch (Exception e) {

        }

        // Genera token
        String jwt = jwtUtils.generateJwtToken(savedUser.getEmail());

        Set<String> roleNames = savedUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new AuthResponse(
                jwt,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                roleNames
        );
    }

    private void validateRegistrationRequest(RegisterRequest request) {
        // Valida email
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new BadRequestException("El email es requerido");
        }
        
        if (!isValidEmail(request.getEmail())) {
            throw new BadRequestException("El formato del email no es válido");
        }

        // Valida contraseña
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new BadRequestException("La contraseña es requerida");
        }
        
        if (request.getPassword().length() < 6) {
            throw new BadRequestException("La contraseña debe tener al menos 6 caracteres");
        }

        // Valida nombres
        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            throw new BadRequestException("El nombre es requerido");
        }
        
        if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
            throw new BadRequestException("Los apellidos son requeridos");
        }

        // Validar rol
        if (request.getRole() == null || request.getRole().trim().isEmpty()) {
            throw new BadRequestException("El tipo de usuario es requerido");
        }
        
        if (!request.getRole().equalsIgnoreCase("CANDIDATE") && 
            !request.getRole().equalsIgnoreCase("COMPANY")) {
            throw new BadRequestException("Tipo de usuario inválido");
        }

        // Valida teléfono si se proporciona
        if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
            if (!isValidPhone(request.getPhone())) {
                throw new BadRequestException("El formato del teléfono no es válido");
            }
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    private boolean isValidPhone(String phone) {
        // Valida que el teléfono contenga solo números, espacios, +, -, (, )
        String phoneRegex = "^[\\d\\s\\+\\-\\(\\)]+$";
        return phone.matches(phoneRegex) && phone.replaceAll("[\\s\\+\\-\\(\\)]", "").length() >= 7;
    }
}

