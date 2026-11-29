package com.survey.surveysystem.web.dto.response.response;

import com.survey.surveysystem.domain.entity.Answer;

public record AnswerResponse(
        Long id,
        Long questionId,
        Long optionId,
        String textAnswer,
        Integer ratingValue
) {
    public static AnswerResponse from(Answer answer) {
        Long optionId = answer.getOption() != null ? answer.getOption().getId() : null;
        return new AnswerResponse(
                answer.getId(),
                answer.getQuestion().getId(),
                optionId,
                answer.getTextAnswer(),
                answer.getRatingValue()
        );
    }
}
