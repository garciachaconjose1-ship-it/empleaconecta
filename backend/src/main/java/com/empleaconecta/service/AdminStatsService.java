package com.empleaconecta.service;

import com.empleaconecta.repository.ApplicationRepository;
import com.empleaconecta.repository.CompanyRepository;
import com.empleaconecta.repository.OfferRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminStatsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();

        // Estadísticas de usuarios
        long totalUsers = userRepository.count();
        long totalCandidates = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream()
                        .anyMatch(r -> r.getName().equals("ROLE_CANDIDATE")))
                .count();
        long totalCompanies = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream()
                        .anyMatch(r -> r.getName().equals("ROLE_COMPANY")))
                .count();
        long totalAdmins = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream()
                        .anyMatch(r -> r.getName().equals("ROLE_ADMIN")))
                .count();
        long enabledUsers = userRepository.findAll().stream()
                .filter(u -> u.getEnabled() != null && u.getEnabled())
                .count();

        stats.put("totalUsers", totalUsers);
        stats.put("totalCandidates", totalCandidates);
        stats.put("totalCompanies", totalCompanies);
        stats.put("totalAdmins", totalAdmins);
        stats.put("enabledUsers", enabledUsers);
        stats.put("disabledUsers", totalUsers - enabledUsers);

        // Estadísticas de empresas
        long totalCompaniesRegistered = companyRepository.count();
        long enabledCompanies = companyRepository.findByEnabledTrue().size();
        stats.put("totalCompaniesRegistered", totalCompaniesRegistered);
        stats.put("enabledCompanies", enabledCompanies);

        // Estadísticas de ofertas
        long totalOffers = offerRepository.count();
        long publishedOffers = offerRepository.findByStatus("PUBLISHED", Pageable.unpaged()).getTotalElements();
        long draftOffers = offerRepository.findByStatus("DRAFT", Pageable.unpaged()).getTotalElements();
        long closedOffers = offerRepository.findByStatus("CLOSED", Pageable.unpaged()).getTotalElements();
        long activeOffers = offerRepository.findActiveOffers(Pageable.unpaged()).getTotalElements();

        stats.put("totalOffers", totalOffers);
        stats.put("publishedOffers", publishedOffers);
        stats.put("draftOffers", draftOffers);
        stats.put("closedOffers", closedOffers);
        stats.put("activeOffers", activeOffers);

        // Estadísticas de aplicaciones
        long totalApplications = applicationRepository.count();
        long appliedApplications = applicationRepository.countByStatus("APPLIED");
        long reviewedApplications = applicationRepository.countByStatus("REVIEWED");
        long acceptedApplications = applicationRepository.countByStatus("ACCEPTED");
        long rejectedApplications = applicationRepository.countByStatus("REJECTED");
        long hiredApplications = applicationRepository.countByStatus("HIRED");
        
        stats.put("totalApplications", totalApplications);
        stats.put("appliedApplications", appliedApplications);
        stats.put("reviewedApplications", reviewedApplications);
        stats.put("acceptedApplications", acceptedApplications);
        stats.put("rejectedApplications", rejectedApplications);
        stats.put("hiredApplications", hiredApplications);

        // Estadísticas de contrataciones (ACCEPTED + HIRED)
        long totalHires = acceptedApplications + hiredApplications;
        stats.put("totalHires", totalHires);

        // Estadísticas de este mes
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDateTime startOfMonth = firstDayOfMonth.atStartOfDay();
        
        long newUsersThisMonth = userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(startOfMonth))
                .count();
        long newOffersThisMonth = offerRepository.findAll().stream()
                .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfMonth))
                .count();
        long newApplicationsThisMonth = applicationRepository.findAll().stream()
                .filter(a -> a.getAppliedAt() != null && a.getAppliedAt().isAfter(startOfMonth))
                .count();

        stats.put("newUsersThisMonth", newUsersThisMonth);
        stats.put("newOffersThisMonth", newOffersThisMonth);
        stats.put("newApplicationsThisMonth", newApplicationsThisMonth);

        // Estadísticas de esta semana
        LocalDate firstDayOfWeek = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
        LocalDateTime startOfWeek = firstDayOfWeek.atStartOfDay();
        
        long newUsersThisWeek = userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(startOfWeek))
                .count();
        long newOffersThisWeek = offerRepository.findAll().stream()
                .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().isAfter(startOfWeek))
                .count();
        long newApplicationsThisWeek = applicationRepository.findAll().stream()
                .filter(a -> a.getAppliedAt() != null && a.getAppliedAt().isAfter(startOfWeek))
                .count();

        stats.put("newUsersThisWeek", newUsersThisWeek);
        stats.put("newOffersThisWeek", newOffersThisWeek);
        stats.put("newApplicationsThisWeek", newApplicationsThisWeek);

        // Estadísticas de hoy
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        
        long newUsersToday = userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(startOfToday))
                .count();
        long newOffersToday = offerRepository.countActiveOffersCreatedToday();
        long newApplicationsToday = applicationRepository.findAll().stream()
                .filter(a -> a.getAppliedAt() != null && a.getAppliedAt().isAfter(startOfToday))
                .count();

        stats.put("newUsersToday", newUsersToday);
        stats.put("newOffersToday", newOffersToday);
        stats.put("newApplicationsToday", newApplicationsToday);

        return stats;
    }
}

