package com.empleaconecta.service;

import com.empleaconecta.dto.CandidateProfileRequest;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.CandidateProfile;
import com.empleaconecta.model.Skill;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.CandidateProfileRepository;
import com.empleaconecta.repository.SkillRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class CandidateProfileService {

    @Autowired
    private CandidateProfileRepository candidateProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Value("${app.upload.dir:uploads/cvs}")
    private String uploadDir;

    @Value("${app.base.url:http://localhost:8080}")
    private String baseUrl;

    public Optional<CandidateProfile> getProfileByUserId(Long userId) {
        return candidateProfileRepository.findByUserId(userId);
    }

    @Transactional
    public CandidateProfile createOrUpdateProfile(Long userId, CandidateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Optional<CandidateProfile> existingProfile = candidateProfileRepository.findByUserId(userId);
        CandidateProfile profile;

        if (existingProfile.isPresent()) {
            profile = existingProfile.get();
        } else {
            profile = new CandidateProfile();
            profile.setUser(user);
        }

        // Actualiza campos
        profile.setBio(request.getBio());
        profile.setLinkedinUrl(request.getLinkedinUrl());
        profile.setGithubUrl(request.getGithubUrl());
        profile.setPortfolioUrl(request.getPortfolioUrl());
        profile.setCurrentPosition(request.getCurrentPosition());
        profile.setYearsOfExperience(request.getYearsOfExperience());
        profile.setEducationLevel(request.getEducationLevel());
        profile.setLocation(request.getLocation());
        profile.setWillingToRelocate(request.getWillingToRelocate() != null ? request.getWillingToRelocate() : false);
        profile.setDesiredSalaryMin(request.getDesiredSalaryMin());
        profile.setDesiredSalaryMax(request.getDesiredSalaryMax());
        profile.setAvailability(request.getAvailability());

        // Actualiza CV URL si se proporciona
        if (request.getCvUrl() != null && !request.getCvUrl().trim().isEmpty()) {
            profile.setCvUrl(request.getCvUrl());
        }

        // Actualiza habilidades (solo si se proporcionan)
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            Set<Skill> skills = new HashSet<>();
            for (Long skillId : request.getSkillIds()) {
                Skill skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));
                skills.add(skill);
            }
            profile.setSkills(skills);
        } else if (request.getSkillIds() != null && request.getSkillIds().isEmpty()) {
            // Si viene una lista vacía, eliminar todas las habilidades
            profile.setSkills(new HashSet<>());
        }

        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile uploadCv(Long userId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }

        // Valida tipo de archivo
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidCvFile(originalFilename)) {
            throw new BadRequestException("Invalid file type. Only PDF, DOC, DOCX files are allowed.");
        }

        // Valida tamaño (max 10MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BadRequestException("File size exceeds 10MB limit");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Crea directorio si no existe
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Genera nombre único para el archivo
        String fileExtension = getFileExtension(originalFilename);
        String uniqueFilename = "cv_" + userId + "_" + UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFilename);

        // Guarda archivo
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Genera URL pública
        String cvUrl = baseUrl + "/uploads/cvs/" + uniqueFilename;

        // Actualiza o crea perfil
        Optional<CandidateProfile> existingProfile = candidateProfileRepository.findByUserId(userId);
        CandidateProfile profile;

        if (existingProfile.isPresent()) {
            profile = existingProfile.get();
        } else {
            profile = new CandidateProfile();
            profile.setUser(user);
        }

        profile.setCvUrl(cvUrl);
        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile addSkill(Long userId, Long skillId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("CandidateProfile", "userId", userId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));

        profile.getSkills().add(skill);
        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile removeSkill(Long userId, Long skillId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("CandidateProfile", "userId", userId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));

        profile.getSkills().remove(skill);
        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public void deleteProfile(Long userId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("CandidateProfile", "userId", userId));

        // Elimina CV si existe
        if (profile.getCvUrl() != null) {
            try {
                String filename = profile.getCvUrl().substring(profile.getCvUrl().lastIndexOf("/") + 1);
                Path filePath = Paths.get(uploadDir, filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                
            }
        }

        candidateProfileRepository.delete(profile);
    }

    private boolean isValidCvFile(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        return extension.equals(".pdf") || extension.equals(".doc") || extension.equals(".docx");
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        return lastDotIndex > 0 ? filename.substring(lastDotIndex) : "";
    }
}

