package com.survey.surveysystem.web.controller;

import com.survey.surveysystem.domain.command.AnswerSubmission;
import com.survey.surveysystem.domain.entity.Answer;
import com.survey.surveysystem.domain.entity.SurveyResponse;
import com.survey.surveysystem.domain.service.SurveyResponseService;
import com.survey.surveysystem.web.dto.response.request.AnswerSubmitRequest;
import com.survey.surveysystem.web.dto.response.request.SurveyResponseSubmitRequest;
import com.survey.surveysystem.web.dto.response.response.AnswerResponse;
import com.survey.surveysystem.web.dto.response.response.SurveyResponseResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/surveys/{surveyId}/responses")
public class SurveyResponseController {

    private final SurveyResponseService responseService;

    @PostMapping
    public ResponseEntity<SurveyResponseResult> submit(
            @PathVariable Long surveyId,
            @Valid @RequestBody SurveyResponseSubmitRequest request
    ) {
        List<AnswerSubmission> submissions = toSubmissions(request.answers());
        SurveyResponse response = responseService.submitResponse(surveyId, request.respondentId(), submissions);
        return ResponseEntity.status(HttpStatus.CREATED).body(SurveyResponseResult.from(response));
    }

    @GetMapping("/me")
    public ResponseEntity<List<AnswerResponse>> getMyResponse(@PathVariable Long surveyId, @RequestParam Long respondentId) {
        SurveyResponse response = responseService.getMyResponse(surveyId, respondentId);
        List<Answer> answers = responseService.getAnswers(response.getId());
        return ResponseEntity.ok(answers.stream().map(AnswerResponse::from).toList());
    }

    @PutMapping
    public ResponseEntity<Void> update(
            @PathVariable Long surveyId,
            @Valid @RequestBody SurveyResponseSubmitRequest request
    ) {
        List<AnswerSubmission> submissions = toSubmissions(request.answers());
        responseService.updateResponse(surveyId, request.respondentId(), submissions);
        return ResponseEntity.noContent().build();
    }

    private List<AnswerSubmission> toSubmissions(List<AnswerSubmitRequest> requests) {
        return requests.stream()
                .map(r -> new AnswerSubmission(r.questionId(), r.optionId(), r.textAnswer(), r.ratingValue()))
                .toList();
    }
}
