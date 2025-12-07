package com.empleaconecta.repository;

import com.empleaconecta.model.SatisfactionSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SatisfactionSurveyRepository extends JpaRepository<SatisfactionSurvey, Long> {
    
    List<SatisfactionSurvey> findByActiveTrue();
    
    List<SatisfactionSurvey> findByTargetTypeAndActiveTrue(String targetType);
    
    List<SatisfactionSurvey> findByActiveTrueOrderByCreatedAtDesc();
    
    long countByActiveTrue();
}

