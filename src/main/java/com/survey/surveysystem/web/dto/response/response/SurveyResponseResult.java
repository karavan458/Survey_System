package com.survey.surveysystem.web.dto.response.response;

import com.survey.surveysystem.domain.entity.SurveyResponse;

public record SurveyResponseResult(
        Long id,
        Long surveyId,
        Long respondentId
) {
    public static SurveyResponseResult from(SurveyResponse response) {
        return new SurveyResponseResult(
                response.getId(),
                response.getSurvey().getId(),
                response.getRespondent().getId()
        );
    }
}
