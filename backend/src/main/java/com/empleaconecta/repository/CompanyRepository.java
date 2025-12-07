package com.empleaconecta.repository;

import com.empleaconecta.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    List<Company> findByUserId(Long userId);
    
    Optional<Company> findByIdAndUserId(Long id, Long userId);
    
    List<Company> findByEnabledTrue();
}

