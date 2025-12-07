package com.empleaconecta.service;

import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Company;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.CompanyRepository;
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
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CompanyService {

    private static final Set<String> ALLOWED_VIDEO_EXTENSIONS = Set.of("mp4", "webm");
    private static final Set<String> ALLOWED_VIDEO_CONTENT_TYPES = Set.of("video/mp4", "video/webm");

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.upload.video-dir:uploads/videos}")
    private String videoUploadDir;

    @Value("${app.base.url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.media.video.max-size-mb:200}")
    private long videoMaxSizeMb;

    public List<Company> getCompaniesByUserId(Long userId) {
        return companyRepository.findByUserId(userId);
    }

    public Company getCompanyById(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    public Company getCompanyByIdAndUserId(Long companyId, Long userId) {
        return companyRepository.findByIdAndUserId(companyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    @Transactional
    public Company createCompany(Company company, Long userId) {
        // Verifica que el usuario existe
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Verifica que el usuario no tenga ya una empresa (opcional, puedes permitir múltiples)
        // Por ahora, permitimos múltiples empresas por usuario

        company.setUser(user);
        company.setEnabled(true);

        return companyRepository.save(company);
    }

    @Transactional
    public Company updateCompany(Long companyId, Company companyDetails, Long userId) {
        Company company = getCompanyByIdAndUserId(companyId, userId);

        if (companyDetails.getName() != null) {
            company.setName(companyDetails.getName());
        }
        if (companyDetails.getDescription() != null) {
            company.setDescription(companyDetails.getDescription());
        }
        if (companyDetails.getWebsite() != null) {
            company.setWebsite(companyDetails.getWebsite());
        }
        if (companyDetails.getLogoUrl() != null) {
            company.setLogoUrl(companyDetails.getLogoUrl());
        }
        if (companyDetails.getIndustry() != null) {
            company.setIndustry(companyDetails.getIndustry());
        }
        if (companyDetails.getCompanySize() != null) {
            company.setCompanySize(companyDetails.getCompanySize());
        }
        if (companyDetails.getLocation() != null) {
            company.setLocation(companyDetails.getLocation());
        }

        return companyRepository.save(company);
    }

    @Transactional
    public void deleteCompany(Long companyId, Long userId) {
        Company company = getCompanyByIdAndUserId(companyId, userId);
        // Eliminar video si existe
        deleteVideoFile(company.getVideoUrl());
        companyRepository.delete(company);
    }

    @Transactional
    public Company uploadCompanyVideo(Long companyId, Long userId, boolean isAdmin, MultipartFile videoFile) {
        if (videoFile == null || videoFile.isEmpty()) {
            throw new BadRequestException("Debes seleccionar un video para subir.");
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        if (!isAdmin && !company.getUser().getId().equals(userId)) {
            throw new BadRequestException("No tienes permiso para actualizar el video de esta empresa.");
        }

        String extension = validateAndGetVideoExtension(videoFile);
        validateVideoSize(videoFile);

        try {
            Path uploadPath = Paths.get(videoUploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Elimina video anterior si existe
            deleteVideoFile(company.getVideoUrl());

            String uniqueFilename = "company_" + companyId + "_" + UUID.randomUUID() + "." + extension;
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(videoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            company.setVideoUrl(buildVideoUrl(uniqueFilename));
            return companyRepository.save(company);
        } catch (IOException e) {
            throw new BadRequestException("Error al guardar el video: " + e.getMessage());
        }
    }

    @Transactional
    public Company removeCompanyVideo(Long companyId, Long userId, boolean isAdmin) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        if (!isAdmin && !company.getUser().getId().equals(userId)) {
            throw new BadRequestException("No tienes permiso para eliminar el video de esta empresa.");
        }

        deleteVideoFile(company.getVideoUrl());
        company.setVideoUrl(null);
        return companyRepository.save(company);
    }

    private void validateVideoSize(MultipartFile file) {
        long maxBytes = videoMaxSizeMb * 1024L * 1024L;
        if (file.getSize() > maxBytes) {
            throw new BadRequestException(String.format(
                    "El video supera el tamaño máximo permitido de %dMB.", videoMaxSizeMb));
        }
    }

    private String validateAndGetVideoExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && originalFilename.contains(".")) {
            String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
            if (ALLOWED_VIDEO_EXTENSIONS.contains(extension)) {
                return extension;
            }
        }

        String contentType = file.getContentType();
        if (contentType != null) {
            contentType = contentType.toLowerCase();
            if (ALLOWED_VIDEO_CONTENT_TYPES.contains(contentType)) {
                if (contentType.endsWith("mp4")) {
                    return "mp4";
                } else if (contentType.endsWith("webm")) {
                    return "webm";
                }
            }
        }

        throw new BadRequestException("Formato de video no permitido. Solo se admiten MP4 o WebM.");
    }

    private String buildVideoUrl(String filename) {
        String normalizedBaseUrl = baseUrl != null ? baseUrl.trim() : "http://localhost:8080";
        if (normalizedBaseUrl.endsWith("/")) {
            normalizedBaseUrl = normalizedBaseUrl.substring(0, normalizedBaseUrl.length() - 1);
        }
        return normalizedBaseUrl + "/uploads/videos/" + filename;
    }

    private void deleteVideoFile(String videoUrl) {
        if (videoUrl == null || videoUrl.isEmpty()) {
            return;
        }

        try {
            String marker = "/uploads/videos/";
            int idx = videoUrl.indexOf(marker);
            if (idx == -1) {
                return;
            }
            String filename = videoUrl.substring(idx + marker.length());
            Path filePath = Paths.get(videoUploadDir).resolve(filename);
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
            
        }
    }
}

