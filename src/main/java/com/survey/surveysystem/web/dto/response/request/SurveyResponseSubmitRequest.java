package com.survey.surveysystem.web.dto.response.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SurveyResponseSubmitRequest(
        @NotNull
        Long respondentId,
        @NotEmpty
        @Valid
        List<AnswerSubmitRequest> answers
) {
}
