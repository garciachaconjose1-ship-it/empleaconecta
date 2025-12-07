package com.empleaconecta.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.empleaconecta.dto.CreateSurveyRequest;
import com.empleaconecta.dto.SubmitSurveyResponseRequest;
import com.empleaconecta.dto.SurveyQuestion;
import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.SatisfactionSurvey;
import com.empleaconecta.model.SurveyResponse;
import com.empleaconecta.model.User;
import com.empleaconecta.repository.SatisfactionSurveyRepository;
import com.empleaconecta.repository.SurveyResponseRepository;
import com.empleaconecta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SatisfactionSurveyService {

    @Autowired
    private SatisfactionSurveyRepository surveyRepository;

    @Autowired
    private SurveyResponseRepository responseRepository;

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public SatisfactionSurvey createSurvey(CreateSurveyRequest request, Long adminUserId) {
        // Valida tipo de objetivo
        if (!isValidTargetType(request.getTargetType())) {
            throw new BadRequestException("Tipo de objetivo inválido. Debe ser: CANDIDATE, COMPANY o ALL");
        }

        // Valida preguntas
        if (request.getQuestions() == null || request.getQuestions().isEmpty()) {
            throw new BadRequestException("El cuestionario debe tener al menos una pregunta");
        }

        // Valida cada pregunta
        for (SurveyQuestion question : request.getQuestions()) {
            validateQuestion(question);
        }

        // Convierte preguntas a JSON
        String questionsJson;
        try {
            questionsJson = objectMapper.writeValueAsString(request.getQuestions());
        } catch (Exception e) {
            throw new BadRequestException("Error al procesar las preguntas: " + e.getMessage());
        }

        // Crea cuestionario
        SatisfactionSurvey survey = new SatisfactionSurvey();
        survey.setTitle(request.getTitle().trim());
        survey.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        survey.setTargetType(request.getTargetType().toUpperCase());
        survey.setQuestions(questionsJson);
        survey.setActive(request.getActive() != null ? request.getActive() : true);

        if (adminUserId != null) {
            Optional<User> adminOpt = userRepository.findById(adminUserId);
            if (adminOpt.isPresent()) {
                survey.setCreatedBy(adminOpt.get());
            }
        }

        return surveyRepository.save(survey);
    }

    public List<SatisfactionSurvey> getActiveSurveys() {
        return surveyRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public List<SatisfactionSurvey> getActiveSurveysByTargetType(String targetType) {
        if ("ALL".equalsIgnoreCase(targetType)) {
            return surveyRepository.findByActiveTrueOrderByCreatedAtDesc();
        }
        return surveyRepository.findByTargetTypeAndActiveTrue(targetType);
    }

    public SatisfactionSurvey getSurveyById(Long id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SatisfactionSurvey", "id", id));
    }

    public List<SurveyQuestion> getSurveyQuestions(Long surveyId) {
        SatisfactionSurvey survey = getSurveyById(surveyId);
        try {
            return objectMapper.readValue(survey.getQuestions(), new TypeReference<List<SurveyQuestion>>() {});
        } catch (Exception e) {
            throw new BadRequestException("Error al leer las preguntas del cuestionario: " + e.getMessage());
        }
    }

    public boolean hasUserResponded(Long surveyId, Long userId) {
        if (userId == null) {
            return false;
        }
        return responseRepository.existsBySurveyIdAndUserId(surveyId, userId);
    }

    @Transactional
    public SurveyResponse submitResponse(Long surveyId, SubmitSurveyResponseRequest request, Long userId) {
        SatisfactionSurvey survey = getSurveyById(surveyId);

        if (!survey.getActive()) {
            throw new BadRequestException("Este cuestionario no está activo");
        }

        // Verifica si el usuario ya respondió
        if (userId != null && hasUserResponded(surveyId, userId)) {
            throw new BadRequestException("Ya has respondido este cuestionario");
        }

        // Obtiene preguntas para validar respuestas
        List<SurveyQuestion> questions = getSurveyQuestions(surveyId);

        // Valida respuestas
        validateResponses(questions, request.getResponses());

        // Convierte respuestas a JSON
        String responsesJson;
        try {
            responsesJson = objectMapper.writeValueAsString(request.getResponses());
        } catch (Exception e) {
            throw new BadRequestException("Error al procesar las respuestas: " + e.getMessage());
        }

        // Crea respuesta
        SurveyResponse response = new SurveyResponse();
        response.setSurvey(survey);
        response.setResponses(responsesJson);

        if (userId != null) {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                response.setUser(userOpt.get());
            }
        }

        return responseRepository.save(response);
    }

    public List<SurveyResponse> getSurveyResponses(Long surveyId) {
        return responseRepository.findBySurveyId(surveyId);
    }

    public long getResponseCount(Long surveyId) {
        return responseRepository.countBySurveyId(surveyId);
    }

    public Map<String, Object> getSurveyStatistics(Long surveyId) {
        getSurveyById(surveyId); // Verifica que existe
        List<SurveyResponse> responses = getSurveyResponses(surveyId);
        List<SurveyQuestion> questions = getSurveyQuestions(surveyId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalResponses", responses.size());
        stats.put("totalQuestions", questions.size());

        // Análisis por pregunta
        List<Map<String, Object>> questionStats = new ArrayList<>();
        for (SurveyQuestion question : questions) {
            Map<String, Object> questionStat = analyzeQuestion(question, responses);
            questionStats.add(questionStat);
        }
        stats.put("questionStats", questionStats);

        return stats;
    }

    @Transactional
    public SatisfactionSurvey updateSurveyStatus(Long id, Boolean active) {
        SatisfactionSurvey survey = getSurveyById(id);
        survey.setActive(active);
        return surveyRepository.save(survey);
    }

    @Transactional
    public void deleteSurvey(Long id) {
        SatisfactionSurvey survey = getSurveyById(id);
        surveyRepository.delete(survey);
    }

    public List<SatisfactionSurvey> getAllSurveys() {
        return surveyRepository.findAll();
    }

    // Métodos privados de validación y análisis

    private boolean isValidTargetType(String targetType) {
        return targetType != null && (
            targetType.equalsIgnoreCase("CANDIDATE") ||
            targetType.equalsIgnoreCase("COMPANY") ||
            targetType.equalsIgnoreCase("ALL")
        );
    }

    private void validateQuestion(SurveyQuestion question) {
        if (question.getId() == null || question.getId().trim().isEmpty()) {
            throw new BadRequestException("Cada pregunta debe tener un ID único");
        }
        if (question.getQuestion() == null || question.getQuestion().trim().isEmpty()) {
            throw new BadRequestException("Cada pregunta debe tener un texto");
        }
        if (question.getType() == null) {
            throw new BadRequestException("Cada pregunta debe tener un tipo");
        }

        // Validaciones específicas por tipo
        switch (question.getType().toUpperCase()) {
            case "MULTIPLE_CHOICE":
                if (question.getOptions() == null || question.getOptions().isEmpty()) {
                    throw new BadRequestException("Las preguntas de opción múltiple deben tener opciones");
                }
                break;
            case "SCALE":
                if (question.getMinValue() == null || question.getMaxValue() == null) {
                    throw new BadRequestException("Las preguntas de escala deben tener valores mínimo y máximo");
                }
                if (question.getMinValue() >= question.getMaxValue()) {
                    throw new BadRequestException("El valor mínimo debe ser menor que el máximo");
                }
                break;
        }
    }

    private void validateResponses(List<SurveyQuestion> questions, Map<String, Object> responses) {
        for (SurveyQuestion question : questions) {
            if (question.getRequired() != null && question.getRequired()) {
                if (!responses.containsKey(question.getId()) || 
                    responses.get(question.getId()) == null ||
                    (responses.get(question.getId()) instanceof String && 
                     ((String) responses.get(question.getId())).trim().isEmpty())) {
                    throw new BadRequestException("La pregunta '" + question.getQuestion() + "' es requerida");
                }
            }

            // Valida formato según tipo
            if (responses.containsKey(question.getId())) {
                Object answer = responses.get(question.getId());
                validateAnswerFormat(question, answer);
            }
        }
    }

    private void validateAnswerFormat(SurveyQuestion question, Object answer) {
        switch (question.getType().toUpperCase()) {
            case "SCALE":
                if (answer instanceof Number) {
                    int value = ((Number) answer).intValue();
                    if (value < question.getMinValue() || value > question.getMaxValue()) {
                        throw new BadRequestException("La respuesta debe estar entre " + 
                            question.getMinValue() + " y " + question.getMaxValue());
                    }
                } else {
                    throw new BadRequestException("La respuesta debe ser un número");
                }
                break;
            case "MULTIPLE_CHOICE":
                if (!question.getOptions().contains(answer.toString())) {
                    throw new BadRequestException("La respuesta debe ser una de las opciones válidas");
                }
                break;
            case "YES_NO":
                if (!"Sí".equals(answer) && !"No".equals(answer) && 
                    !"Si".equals(answer) && !"si".equals(answer) && 
                    !"no".equals(answer) && !"YES".equals(answer) && 
                    !"NO".equals(answer) && !"yes".equals(answer) && 
                    !"no".equals(answer)) {
                    throw new BadRequestException("La respuesta debe ser 'Sí' o 'No'");
                }
                break;
        }
    }

    private Map<String, Object> analyzeQuestion(SurveyQuestion question, List<SurveyResponse> responses) {
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("questionId", question.getId());
        analysis.put("question", question.getQuestion());
        analysis.put("type", question.getType());

        List<Object> answers = new ArrayList<>();
        for (SurveyResponse response : responses) {
            try {
                Map<String, Object> responseMap = objectMapper.readValue(
                    response.getResponses(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                if (responseMap.containsKey(question.getId())) {
                    answers.add(responseMap.get(question.getId()));
                }
            } catch (Exception e) {
                // Ignora respuestas mal formateadas
            }
        }

        analysis.put("totalAnswers", answers.size());

        // Análisis específico por tipo
        switch (question.getType().toUpperCase()) {
            case "SCALE":
                if (!answers.isEmpty()) {
                    double sum = answers.stream()
                        .filter(a -> a instanceof Number)
                        .mapToDouble(a -> ((Number) a).doubleValue())
                        .sum();
                    double avg = sum / answers.size();
                    analysis.put("average", Math.round(avg * 100.0) / 100.0);
                    analysis.put("min", answers.stream()
                        .filter(a -> a instanceof Number)
                        .mapToDouble(a -> ((Number) a).doubleValue())
                        .min()
                        .orElse(0.0));
                    analysis.put("max", answers.stream()
                        .filter(a -> a instanceof Number)
                        .mapToDouble(a -> ((Number) a).doubleValue())
                        .max()
                        .orElse(0.0));
                }
                break;
            case "MULTIPLE_CHOICE":
            case "YES_NO":
                Map<String, Long> counts = answers.stream()
                    .collect(Collectors.groupingBy(
                        a -> a.toString(),
                        Collectors.counting()
                    ));
                analysis.put("distribution", counts);
                break;
            case "TEXT":
                analysis.put("sampleAnswers", answers.stream()
                    .limit(5)
                    .map(Object::toString)
                    .collect(Collectors.toList()));
                break;
        }

        return analysis;
    }
}

