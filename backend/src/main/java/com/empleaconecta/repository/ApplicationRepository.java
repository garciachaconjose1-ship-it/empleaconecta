package com.empleaconecta.repository;

import com.empleaconecta.model.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio responsable de gestionar el acceso a datos de la entidad {@link Application},
 * que representa las candidaturas de los usuarios a las ofertas de empleo.
 *
 * Además de las operaciones CRUD básicas proporcionadas por {@link JpaRepository},
 * este repositorio define consultas específicas para:
 * - Comprobar si un usuario ya se ha inscrito en una oferta.
 * - Obtener las candidaturas de un usuario (con sus ofertas y empresas).
 * - Obtener las candidaturas de una oferta (con usuario y empresa).
 * - Obtener candidaturas para todas las ofertas de una empresa.
 * - Estadísticas por estado, usuario y empresa.
 *
 */

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    Optional<Application> findByUserIdAndOfferId(Long userId, Long offerId);
    
    boolean existsByUserIdAndOfferId(Long userId, Long offerId);
    
    @EntityGraph(attributePaths = {"offer", "offer.company"})
    @Query("SELECT a FROM Application a WHERE a.user.id = :userId")
    Page<Application> findByUserId(Long userId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"user", "offer", "offer.company"})
    @Query("SELECT a FROM Application a WHERE a.offer.id = :offerId")
    Page<Application> findByOfferId(Long offerId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"user", "offer", "offer.company"})
    @Query("SELECT a FROM Application a WHERE a.offer.company.user.id = :userId")
    Page<Application> findByCompanyUserId(Long userId, Pageable pageable);
    
    List<Application> findByOfferIdAndStatus(Long offerId, String status);
    
    long countByOfferId(Long offerId);
    
    long countByUserIdAndStatus(Long userId, String status);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.offer.company.user.id = :userId")
    long countByCompanyUserId(Long userId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status")
    long countByStatus(String status);
}

