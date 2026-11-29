package com.survey.surveysystem.domain.service;

import com.survey.surveysystem.domain.command.AnswerSubmission;
import com.survey.surveysystem.domain.entity.*;
import com.survey.surveysystem.domain.repository.question.QuestionOptionRepository;
import com.survey.surveysystem.domain.repository.question.QuestionRepository;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AnswerFactory {

    private static final int ANSWER_TEXT_MAX = 500;
    private static final int RATING_MIN = 1;
    private static final int RATING_MAX = 5;

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;

    public List<Answer> buildAnswers(Survey survey, SurveyResponse response, List<AnswerSubmission> submissions) {
        List<Question> questions = questionRepository.findBySurveyIdOrderByOrderNum(survey.getId());
        Map<Long, List<AnswerSubmission>> submissionByQId = submissions.stream()
                .collect(Collectors.groupingBy(AnswerSubmission::questionId));

        List<Answer> answers = new ArrayList<>();
        for (Question question : questions) {
            List<AnswerSubmission> questionSubmissions =
                    submissionByQId.getOrDefault(question.getId(), List.of());
            validateRequired(question, questionSubmissions);
            answers.addAll(buildAnswerForQuestion(response, question, questionSubmissions));
        }

        return answers;
    }

    private void validateRequired(Question question, List<AnswerSubmission> submissions) {
        if(question.isRequired() && submissions.isEmpty()) {
            throw new CustomException(ErrorCode.REQUIRED_QUESTION_NOT_ANSWERED);
        }
    }

    private List<Answer> buildAnswerForQuestion(SurveyResponse response,Question question, List<AnswerSubmission> submissions) {
        if(submissions.isEmpty()) {
            return List.of();
        }

        return switch (question.getType()) {
            case SINGLE_CHOICE -> List.of(buildOptionAnswer(response, question, submissions.get(0)));
            case MULTI_CHOICE -> submissions.stream()
                    .map(s -> buildOptionAnswer(response, question, s))
                    .toList();
            case TEXT -> List.of(buildTextAnswer(response, question, submissions.get(0)));
            case RATING -> List.of(buildRatingAnswer(response, question, submissions.get(0)));
        };
    }

    private Answer buildOptionAnswer(SurveyResponse response, Question question, AnswerSubmission submission) {
        Long optionId = submission.optionId();

        if(optionId == null || !optionRepository.existsByIdAndQuestionId(optionId, question.getId())) {
            throw new CustomException(ErrorCode.INVALID_ANSWER_OPTION);
        }
        QuestionOption answer = optionRepository.findById(optionId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
        return Answer.createOptionAnswer(response, question, answer);
    }

    private Answer buildTextAnswer(SurveyResponse response, Question question, AnswerSubmission submission) {
        String answer = submission.textAnswer();

        if(answer == null || answer.isBlank()) {
            throw new CustomException(ErrorCode.REQUIRED_QUESTION_NOT_ANSWERED);
        }
        if(answer.length() > ANSWER_TEXT_MAX) {
            throw new CustomException(ErrorCode.ANSWER_TEXT_TOO_LONG);
        }
        return Answer.createTextAnswer(response, question, answer);
    }

    private Answer buildRatingAnswer(SurveyResponse response, Question question, AnswerSubmission submission) {
        Integer answer = submission.ratingValue();

        if(answer == null || answer < RATING_MIN || answer > RATING_MAX) {
            throw new CustomException(ErrorCode.INVALID_RATING_VALUE);
        }
        return Answer.createRatingAnswer(response, question, answer);
    }
}
