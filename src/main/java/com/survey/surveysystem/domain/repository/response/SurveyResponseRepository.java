package com.survey.surveysystem.domain.repository.response;

import com.survey.surveysystem.domain.entity.SurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, Long> {

    Optional<SurveyResponse> findBySurveyIdAndRespondentId(Long surveyId, Long respondentId);
    boolean existsBySurveyId(Long surveyId);
}
