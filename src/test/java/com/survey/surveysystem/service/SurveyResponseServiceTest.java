package com.survey.surveysystem.service;

import com.survey.surveysystem.domain.command.AnswerSubmission;
import com.survey.surveysystem.domain.entity.*;
import com.survey.surveysystem.domain.repository.response.AnswerRepository;
import com.survey.surveysystem.domain.repository.response.SurveyResponseRepository;
import com.survey.surveysystem.domain.repository.survey.SurveyRepository;
import com.survey.surveysystem.domain.repository.survey.SurveyTargetRepository;
import com.survey.surveysystem.domain.repository.user.UserRepository;
import com.survey.surveysystem.domain.service.AnswerFactory;
import com.survey.surveysystem.domain.service.SurveyResponseService;
import com.survey.surveysystem.global.exception.CustomException;
import com.survey.surveysystem.global.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SurveyResponseServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SurveyRepository surveyRepository;

    @Mock
    private SurveyTargetRepository targetRepository;

    @Mock
    private SurveyResponseRepository responseRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private AnswerFactory answerFactory;

    @InjectMocks
    private SurveyResponseService surveyResponseService;

    private Survey survey;
    private User respondent;
    private Department department;

    @BeforeEach
    void setUp() {
        survey = Survey.create("설문", "설명", false, LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), null);
        ReflectionTestUtils.setField(survey, "id", 1L);
        survey.changeStatus(Survey.SurveyStatus.ACTIVE);

        department = Department.create("개발팀", "백엔드 / 프론트엔드");
        ReflectionTestUtils.setField(department, "id", 1L);

        respondent = User.create("respondent@test.com", "pw", "응답자", User.Role.EMPLOYEE, department, "사원", LocalDate.now());
        ReflectionTestUtils.setField(respondent, "id", 2L);
    }

    @Test
    @DisplayName("응답 가능한 설문에 정상적으로 응답을 제출한다")
    void submitResponse_success() {
        // given
        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));
        when(targetRepository.findBySurveyId(1L)).thenReturn(List.of());
        when(responseRepository.findBySurveyIdAndRespondentId(1L, 2L)).thenReturn(Optional.empty());
        when(answerFactory.buildAnswers(any(), any(), any())).thenReturn(List.of());

        List<AnswerSubmission> submissions = List.of();

        // when
        com.survey.surveysystem.domain.entity.SurveyResponse result = surveyResponseService.submitResponse(1L, 2L, submissions);

        // then
        assertThat(result).isNotNull();
        verify(responseRepository).save(any(SurveyResponse.class));
        verify(answerRepository).saveAll(any());
    }

    @Test
    @DisplayName("ACTIVE 상태가 아닌 설문에 응답하면 예외")
    void submitResponse_surveyNotACTIVE() {
        // given
        ReflectionTestUtils.setField(survey, "status", Survey.SurveyStatus.DRAFT);
        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));

        // when, then
        assertThatThrownBy(() -> surveyResponseService.submitResponse(1L, 2L, List.of()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SURVEY_NOT_ACTIVE);
    }

    @Test
    @DisplayName("응답 기간이 아닌 경우 예외")
    void submitResponse_notInPeriod() {
        // given
        ReflectionTestUtils.setField(survey, "endDate", LocalDate.now().minusDays(1));
        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));

        // when, then
        assertThatThrownBy(() -> surveyResponseService.submitResponse(1L, 2L , List.of()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SURVEY_NOT_IN_PERIOD);
    }

    @Test
    @DisplayName("타겟 부서가 아니면 예외")
    void submitResponse_notTarget() {
        // given
        Department otherDept = Department.create("영업팀", "영업부서");
        ReflectionTestUtils.setField(otherDept, "id", 99L);
        SurveyTarget target = SurveyTarget.create(survey, otherDept);

        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));
        when(targetRepository.findBySurveyId(1L)).thenReturn(List.of(target));

        // when, then
        assertThatThrownBy(() -> surveyResponseService.submitResponse(1L, 2L , List.of()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_SURVEY_TARGET);
    }

    @Test
    @DisplayName("이미 응답한 설문에 다시 제출하면 예외")
    void submitResponse_alreadyResponse() {
        // given
        SurveyResponse already = SurveyResponse.create(survey, respondent);

        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));
        when(targetRepository.findBySurveyId(1L)).thenReturn(List.of());
        when(responseRepository.findBySurveyIdAndRespondentId(1L, 2L)).thenReturn(Optional.of(already));

        // when then
        assertThatThrownBy(() -> surveyResponseService.submitResponse(1L, 2L, List.of()))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ALREADY_RESPONDED);
    }

    @Test
    @DisplayName("응답을 정상적으로 조회")
    void getMyResponse() {
        // given
        SurveyResponse myResponse = SurveyResponse.create(survey, respondent);
        ReflectionTestUtils.setField(myResponse, "id", 10L);
        when(responseRepository.findBySurveyIdAndRespondentId(1L, 2L)).thenReturn(Optional.of(myResponse));

        // when
        SurveyResponse response = surveyResponseService.getMyResponse(1L, 2L);

        // then
        assertThat(response).isEqualTo(myResponse);
    }

    @Test
    @DisplayName("응답 수정 시 기존 답변은 삭제되고 새로 저장")
    void updateResponse_success() {
        // given
        SurveyResponse oldResponse = SurveyResponse.create(survey, respondent);
        ReflectionTestUtils.setField(oldResponse, "id", 10L);

        when(surveyRepository.findById(1L)).thenReturn(Optional.of(survey));
        when(userRepository.findById(2L)).thenReturn(Optional.of(respondent));
        when(responseRepository.findBySurveyIdAndRespondentId(1L, 2L)).thenReturn(Optional.of(oldResponse));
        when(targetRepository.findBySurveyId(1L)).thenReturn(List.of());
        when(answerFactory.buildAnswers(any(), any(), any())).thenReturn(List.of());

        // when
        surveyResponseService.updateResponse(1L, 2L, List.of());

        // then
        verify(answerRepository).deleteByResponseId(10L);
        verify(answerRepository).saveAll(any());
    }
}
