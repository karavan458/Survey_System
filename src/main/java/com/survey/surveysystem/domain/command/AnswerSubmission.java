package com.survey.surveysystem.domain.command;

public record AnswerSubmission(
        Long questionId,
        Long optionId,
        String textAnswer,
        Integer ratingValue
) {
}
