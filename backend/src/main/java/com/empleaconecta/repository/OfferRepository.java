package com.empleaconecta.repository;

import com.empleaconecta.model.Offer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    
    Page<Offer> findByStatus(String status, Pageable pageable);
    
    Page<Offer> findByCompanyId(Long companyId, Pageable pageable);
    
    @Query("SELECT o FROM Offer o WHERE o.status = 'PUBLISHED' AND (o.expiresAt IS NULL OR o.expiresAt > CURRENT_TIMESTAMP)")
    Page<Offer> findActiveOffers(Pageable pageable);
    
    @Query("SELECT o FROM Offer o WHERE o.status = 'PUBLISHED' " +
           "AND (o.expiresAt IS NULL OR o.expiresAt > CURRENT_TIMESTAMP) " +
           "AND (LOWER(o.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(o.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Offer> searchActiveOffers(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT o FROM Offer o WHERE o.status = 'PUBLISHED' " +
           "AND (o.expiresAt IS NULL OR o.expiresAt > CURRENT_TIMESTAMP) " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(o.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(o.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:location IS NULL OR :location = '' OR LOWER(o.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:contractType IS NULL OR :contractType = '' OR o.contractType = :contractType)")
    Page<Offer> findActiveOffersWithFilters(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("contractType") String contractType,
            Pageable pageable);
    
    @Query("SELECT DISTINCT o.location FROM Offer o " +
           "WHERE o.status = 'PUBLISHED' " +
           "AND (o.expiresAt IS NULL OR o.expiresAt > CURRENT_TIMESTAMP) " +
           "AND o.location IS NOT NULL AND o.location != '' " +
           "ORDER BY o.location")
    List<String> findDistinctActiveLocations();
    
    @Query("SELECT DISTINCT o.contractType FROM Offer o " +
           "WHERE o.status = 'PUBLISHED' " +
           "AND (o.expiresAt IS NULL OR o.expiresAt > CURRENT_TIMESTAMP) " +
           "AND o.contractType IS NOT NULL AND o.contractType != '' " +
           "ORDER BY o.contractType")
    List<String> findDistinctActiveContractTypes();
    
    @Query(value = "SELECT COUNT(*) FROM offers o " +
           "WHERE o.status = 'PUBLISHED' " +
           "AND (o.expires_at IS NULL OR o.expires_at > NOW()) " +
           "AND DATE(o.created_at) = CURDATE()", 
           nativeQuery = true)
    Long countActiveOffersCreatedToday();
    
    @Query("SELECT o FROM Offer o JOIN o.company c WHERE c.user.id = :userId ORDER BY o.createdAt DESC")
    Page<Offer> findByCompanyUserId(@Param("userId") Long userId, Pageable pageable);
    
    List<Offer> findTop10ByStatusOrderByCreatedAtDesc(String status);
    
    @Query("SELECT o FROM Offer o WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(o.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(o.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR :status = '' OR o.status = :status)")
    Page<Offer> searchAllOffers(@Param("keyword") String keyword, @Param("status") String status, Pageable pageable);
}

