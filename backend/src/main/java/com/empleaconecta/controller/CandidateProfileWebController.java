package com.empleaconecta.controller;

import com.empleaconecta.dto.CandidateProfileRequest;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.CandidateProfile;
import com.empleaconecta.model.Skill;
import com.empleaconecta.repository.CandidateProfileRepository;
import com.empleaconecta.repository.SkillRepository;
import com.empleaconecta.security.UserDetailsImpl;
import com.empleaconecta.service.CandidateProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * Controlador web (Thymeleaf) para la gestión del perfil de candidato.
 *
 * Ruta base: /profile/candidate
 *
 * Solo accesible para usuarios con rol CANDIDATE.
 *
 * Funcionalidades:
 *  - Ver el perfil del candidato.
 *  - Crear y editar el perfil.
 *  - Subir CV.
 *  - Añadir y eliminar habilidades (skills).
 *  - Eliminar el perfil completo.
 */
@Controller
@RequestMapping("/profile/candidate")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateProfileWebController {

    @Autowired
    private CandidateProfileService candidateProfileService;

    @Autowired
    private CandidateProfileRepository candidateProfileRepository;

    @Autowired
    private SkillRepository skillRepository;
    /**
     * Muestra la vista de perfil del candidato.
     *
     * GET /profile/candidate
     *
     * Carga el perfil si existe y muestra mensajes de éxito/error
     * procedentes de la sesión (FlashAttributes) o de parámetros.
     */
    @GetMapping
    public String viewProfile(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String success,
            Model model,
            jakarta.servlet.http.HttpSession session) {
        
        // Obtiene mensajes de error/success de la sesión (flash attributes) o de parámetros
        if (error != null) {
            model.addAttribute("error", error);
        } else if (session.getAttribute("error") != null) {
            model.addAttribute("error", session.getAttribute("error"));
            session.removeAttribute("error");
        }
        // Obtiene mensaje de éxito (de parámetro o de sesión)
        if (success != null) {
            model.addAttribute("success", success);
        } else if (session.getAttribute("success") != null) {
            model.addAttribute("success", session.getAttribute("success"));
            session.removeAttribute("success");
        }
     // Carga el perfil del candidato logado, si existe
        Optional<CandidateProfile> profileOpt = candidateProfileService.getProfileByUserId(userDetails.getId());
        
        if (profileOpt.isPresent()) {
            CandidateProfile profile = profileOpt.get();
            model.addAttribute("profile", profile);
            model.addAttribute("hasProfile", true);
        } else {
            model.addAttribute("hasProfile", false);
        }
        
        model.addAttribute("pageTitle", "Mi Perfil");
        return "profile/candidate/view";
    }

    /**
     * Muestra el formulario para crear un nuevo perfil.
     *
     * GET /profile/candidate/create
     *
     * Si el usuario ya tiene perfil, se le redirige directamente a la edición.
     */
    @GetMapping("/create")
    public String showCreateForm(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model) {
        
        // Verifica si ya tiene perfil
        if (candidateProfileRepository.existsByUserId(userDetails.getId())) {
            return "redirect:/profile/candidate/edit";
        }
        
        model.addAttribute("profileRequest", new CandidateProfileRequest());
        model.addAttribute("allSkills", skillRepository.findAll());
        model.addAttribute("selectedSkillIds", List.<Long>of());
        model.addAttribute("pageTitle", "Crear Perfil");
        return "profile/candidate/create";
    }
    /**
     * Muestra el formulario de edición del perfil existente.
     *
     * GET /profile/candidate/edit
     *
     * Carga los datos del perfil en un DTO (CandidateProfileRequest)
     * para precargar el formulario.
     */

    @GetMapping("/edit")
    public String showEditForm(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        Optional<CandidateProfile> profileOpt = candidateProfileService.getProfileByUserId(userDetails.getId());
     // Si el candidato no tiene perfil, se le fuerza a crearlo primero
        if (!profileOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "No tienes un perfil. Por favor, créalo primero.");
            return "redirect:/profile/candidate/create";
        }
        
        CandidateProfile profile = profileOpt.get();
        CandidateProfileRequest request = new CandidateProfileRequest();
     // Mapear la entidad CandidateProfile al DTO CandidateProfileRequest
        request.setBio(profile.getBio());
        request.setCvUrl(profile.getCvUrl());
        request.setLinkedinUrl(profile.getLinkedinUrl());
        request.setGithubUrl(profile.getGithubUrl());
        request.setPortfolioUrl(profile.getPortfolioUrl());
        request.setCurrentPosition(profile.getCurrentPosition());
        request.setYearsOfExperience(profile.getYearsOfExperience());
        request.setEducationLevel(profile.getEducationLevel());
        request.setLocation(profile.getLocation());
        request.setWillingToRelocate(profile.getWillingToRelocate());
        request.setDesiredSalaryMin(profile.getDesiredSalaryMin());
        request.setDesiredSalaryMax(profile.getDesiredSalaryMax());
        request.setAvailability(profile.getAvailability());
        request.setSkillIds(profile.getSkills().stream()
                .map(Skill::getId)
                .collect(Collectors.toList()));
        
        model.addAttribute("profileRequest", request);
        model.addAttribute("profile", profile);
        model.addAttribute("allSkills", skillRepository.findAll());
        model.addAttribute("selectedSkillIds", request.getSkillIds());
        model.addAttribute("pageTitle", "Editar Perfil");
        return "profile/candidate/edit";
    }
    /**
     * Procesa la creación del perfil de candidato.
     *
     * POST /profile/candidate
     *
     * Usa CandidateProfileRequest con validaciones (@Valid) y BindingResult
     * para manejar errores del formulario.
     *
     * También admite skillIds como string separado por comas (desde el frontend).
     */

    @PostMapping
    public String createProfile(
            @Valid @ModelAttribute CandidateProfileRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String skillIds,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        // Procesar skillIds si viene como string separado por comas
        if (skillIds != null && !skillIds.trim().isEmpty()) {
            try {
                List<Long> skillIdList = java.util.Arrays.stream(skillIds.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                request.setSkillIds(skillIdList);
            } catch (NumberFormatException e) {
                // Ignora si hay un error en el formato
            }
        }
     // Si hay errores de validación, devolvemos el formulario con los datos y listas cargadas
        if (bindingResult.hasErrors()) {
            model.addAttribute("allSkills", skillRepository.findAll());
            model.addAttribute("selectedSkillIds", request.getSkillIds() != null ? request.getSkillIds() : List.<Long>of());
            model.addAttribute("pageTitle", "Crear Perfil");
            return "profile/candidate/create";
        }
        
        try {
            candidateProfileService.createOrUpdateProfile(userDetails.getId(), request);
            redirectAttributes.addFlashAttribute("success", "Perfil creado exitosamente.");
            return "redirect:/profile/candidate";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear el perfil: " + e.getMessage());
            return "redirect:/profile/candidate/create";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear el perfil: " + e.getMessage());
            return "redirect:/profile/candidate/create";
        }
    }
    /**
     * Procesa la actualización de un perfil ya existente.
     *
     * POST /profile/candidate/update
     *
     * La lógica es muy similar a createProfile, pero se asume que ya existe un perfil.
     */
    @PostMapping("/update")
    public String updateProfile(
            @Valid @ModelAttribute CandidateProfileRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) String skillIds,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        // Procesar skillIds si viene como string separado por comas
        if (skillIds != null && !skillIds.trim().isEmpty()) {
            try {
                List<Long> skillIdList = java.util.Arrays.stream(skillIds.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
                request.setSkillIds(skillIdList);
            } catch (NumberFormatException e) {
                // Ignora si hay un error en el formato
            }
        }
        
        if (bindingResult.hasErrors()) {
        	// Recuperar el perfil actual para mostrarlo en la vista
            Optional<CandidateProfile> profileOpt = candidateProfileService.getProfileByUserId(userDetails.getId());
            model.addAttribute("profile", profileOpt.orElse(null));
            model.addAttribute("allSkills", skillRepository.findAll());
            model.addAttribute("selectedSkillIds", request.getSkillIds() != null ? request.getSkillIds() : List.<Long>of());
            model.addAttribute("pageTitle", "Editar Perfil");
            return "profile/candidate/edit";
        }
        
        try {
            candidateProfileService.createOrUpdateProfile(userDetails.getId(), request);
            redirectAttributes.addFlashAttribute("success", "Perfil actualizado exitosamente.");
            return "redirect:/profile/candidate";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
            return "redirect:/profile/candidate/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el perfil: " + e.getMessage());
            return "redirect:/profile/candidate/edit";
        }
    }
    /**
     * Maneja la subida del CV del candidato.
     *
     * POST /profile/candidate/upload-cv
     *
     * Recibe un archivo MultipartFile que se procesa en CandidateProfileService.
     */
    @PostMapping("/upload-cv")
    public String uploadCv(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            candidateProfileService.uploadCv(userDetails.getId(), file);
            redirectAttributes.addFlashAttribute("success", "CV subido exitosamente.");
        } catch (BadRequestException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error al subir el archivo: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al subir el CV: " + e.getMessage());
        }
        
        return "redirect:/profile/candidate";
    }
    /**
     * Añade una habilidad al perfil del candidato.
     *
     * POST /profile/candidate/skills/add
     */
    @PostMapping("/skills/add")
    public String addSkill(
            @RequestParam Long skillId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            candidateProfileService.addSkill(userDetails.getId(), skillId);
            redirectAttributes.addFlashAttribute("success", "Habilidad agregada exitosamente.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al agregar la habilidad: " + e.getMessage());
        }
        
        return "redirect:/profile/candidate";
    }
    /**
     * Elimina una habilidad del perfil del candidato.
     *
     * POST /profile/candidate/skills/remove
     */
    @PostMapping("/skills/remove")
    public String removeSkill(
            @RequestParam Long skillId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            candidateProfileService.removeSkill(userDetails.getId(), skillId);
            redirectAttributes.addFlashAttribute("success", "Habilidad eliminada exitosamente.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la habilidad: " + e.getMessage());
        }
        
        return "redirect:/profile/candidate";
    }
    /**
     * Elimina por completo el perfil de candidato del usuario autenticado.
     *
     * POST /profile/candidate/delete
     *
     * Tras eliminar, redirige a la pantalla de creación de perfil.
     */
    @PostMapping("/delete")
    public String deleteProfile(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            candidateProfileService.deleteProfile(userDetails.getId());
            redirectAttributes.addFlashAttribute("success", "Perfil eliminado exitosamente.");
            return "redirect:/profile/candidate/create";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile/candidate";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el perfil: " + e.getMessage());
            return "redirect:/profile/candidate";
        }
    }
}

