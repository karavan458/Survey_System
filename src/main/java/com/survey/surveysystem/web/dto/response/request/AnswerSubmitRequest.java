package com.survey.surveysystem.web.dto.response.request;

import jakarta.validation.constraints.NotNull;

public record AnswerSubmitRequest(
        @NotNull
        Long questionId,
        Long optionId,
        String textAnswer,
        Integer ratingValue
) {
}
