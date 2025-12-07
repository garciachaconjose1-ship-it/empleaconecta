package com.empleaconecta.repository;

import com.empleaconecta.model.SatisfactionSurvey;
import com.empleaconecta.model.SurveyResponse;
import com.empleaconecta.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, Long> {
    
    List<SurveyResponse> findBySurvey(SatisfactionSurvey survey);
    
    List<SurveyResponse> findBySurveyId(Long surveyId);
    
    Optional<SurveyResponse> findBySurveyAndUser(SatisfactionSurvey survey, User user);
    
    boolean existsBySurveyIdAndUserId(Long surveyId, Long userId);
    
    long countBySurvey(SatisfactionSurvey survey);
    
    long countBySurveyId(Long surveyId);
}

