package com.survey.surveysystem.domain.service;

import com.survey.surveysystem.domain.command.AnswerSubmission;
import com.survey.surveysystem.domain.entity.*;
import com.survey.surveysystem.domain.repository.response.AnswerRepository;
import com.survey.surveysystem.domain.repository.response.SurveyResponseRepository;
import com.survey.surveysystem.domain.repository.survey.SurveyRepository;
import com.survey.surveysystem.domain.repository.survey.SurveyTargetRepository;
import com.survey.surveysystem.domain.repository.user.UserRepository;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SurveyResponseService {

    private final UserRepository userRepository;
    private final SurveyRepository surveyRepository;
    private final SurveyTargetRepository targetRepository;
    private final SurveyResponseRepository responseRepository;
    private final AnswerRepository answerRepository;
    private final AnswerFactory answerFactory;

    @Transactional
    public SurveyResponse submitResponse(Long surveyId, Long respondentId, List<AnswerSubmission> submissions) {
        Survey survey = findSurvey(surveyId);
        User respondent = findUser(respondentId);

        validateAnswerable(survey, respondent);
        validateSubmitted(surveyId, respondentId);

        SurveyResponse response = SurveyResponse.create(survey, respondent);
        responseRepository.save(response);

        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);
        answerRepository.saveAll(answers);

        return response;
    }

    public SurveyResponse getMyResponse(Long surveyId, Long respondentId) {
        return findResponse(surveyId, respondentId);
    }

    public List<Answer> getAnswers(Long responseId) {
        return answerRepository.findByResponseId(responseId);
    }

    @Transactional
    public void updateResponse(Long surveyId, Long respondentId, List<AnswerSubmission> submissions) {
        Survey survey = findSurvey(surveyId);
        User respondent = findUser(respondentId);
        SurveyResponse response = findResponse(surveyId, respondentId);

        validateAnswerable(survey, respondent);

        answerRepository.deleteByResponseId(response.getId());
        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);
        answerRepository.saveAll(answers);
    }

    // -- 검증 --
    private void validateAnswerable(Survey survey, User respondent) {
        if(survey.getStatus() != Survey.SurveyStatus.ACTIVE) {
            throw new CustomException(ErrorCode.SURVEY_NOT_ACTIVE);
        }

        LocalDate today = LocalDate.now();
        if(today.isBefore(survey.getStartDate()) || today.isAfter(survey.getEndDate())) {
            throw new CustomException(ErrorCode.SURVEY_NOT_IN_PERIOD);
        }

        validateTarget(survey, respondent);
    }

    private void validateTarget(Survey survey, User respondent) {
        List<SurveyTarget> targets = targetRepository.findBySurveyId(survey.getId());
        if(targets.isEmpty()) {
            return;
        }

        Long respondentDeptId = respondent.getDepartment().getId();
        boolean eligible = targets.stream()
                .anyMatch(t -> t.getDepartment().getId().equals(respondentDeptId));
        if(!eligible) {
            throw new CustomException(ErrorCode.NOT_SURVEY_TARGET);
        }
    }

    private void validateSubmitted(Long surveyId, Long respondentId) {
        if(responseRepository.findBySurveyIdAndRespondentId(surveyId, respondentId).isPresent()) {
            throw new CustomException(ErrorCode.ALREADY_RESPONDED);
        }
    }

    // -- 조회 --
    private Survey findSurvey(Long id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }

    private SurveyResponse findResponse(Long surveyId, Long respondentId) {
        return responseRepository.findBySurveyIdAndRespondentId(surveyId, respondentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND));
    }
}
