package com.survey.surveysystem.service;

import com.survey.surveysystem.domain.command.AnswerSubmission;
import com.survey.surveysystem.domain.entity.*;
import com.survey.surveysystem.domain.repository.question.QuestionOptionRepository;
import com.survey.surveysystem.domain.repository.question.QuestionRepository;
import com.survey.surveysystem.domain.service.AnswerFactory;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AnswerFactoryTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionOptionRepository optionRepository;

    @InjectMocks
    private AnswerFactory answerFactory;

    private Survey survey;
    private SurveyResponse response;

    @BeforeEach
    void setUp() {
        survey = Survey.create("설문", "설명", false, LocalDate.now().minusDays(1), LocalDate.now().plusDays(7), null);
        ReflectionTestUtils.setField(survey, "id", 1L);
        response = SurveyResponse.create(survey, null);
    }

    private Question createQuestion(Long id, Question.QuestionType type, boolean isRequired) {
        Question question = Question.create(survey, "질문", type, 1, isRequired, false);
        ReflectionTestUtils.setField(question, "id", id);
        return question;
    }

    private QuestionOption createOption(Long id, Question question) {
        QuestionOption option = QuestionOption.create(question, "옵션", 1);
        ReflectionTestUtils.setField(option, "id", id);
        return option;
    }

    @Test
    @DisplayName("단일 선택형 문항에 답변하면 Answer가 1개 생성")
    void buildAnswers_singleChoice() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.SINGLE_CHOICE, true);
        QuestionOption option = createOption(100L, question);

        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));
        when(optionRepository.existsByIdAndQuestionId(100L, 10L)).thenReturn(true);
        when(optionRepository.findById(100L)).thenReturn(Optional.of(option));

        List<AnswerSubmission> submissions = List.of(
                new AnswerSubmission(10L, 100L, null, null));

        // when
        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);

        // then
        assertThat(answers).hasSize(1);
        assertThat(answers.get(0).getOption()).isEqualTo(option);
    }

    @Test
    @DisplayName("복수 선택형 문항에 답변하면 Answer가 선택한 개수만큼 생성")
    void buildAnswers_multiChoice() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.MULTI_CHOICE, false);
        QuestionOption option1 = createOption(100L, question);
        QuestionOption option2 = createOption(101L, question);

        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));
        when(optionRepository.existsByIdAndQuestionId(100L, 10L)).thenReturn(true);
        when(optionRepository.existsByIdAndQuestionId(101L, 10L)).thenReturn(true);
        when(optionRepository.findById(100L)).thenReturn(Optional.of(option1));
        when(optionRepository.findById(101L)).thenReturn(Optional.of(option2));

        List<AnswerSubmission> submissions = List.of(
                new AnswerSubmission(10L, 100L, null, null),
                new AnswerSubmission(10L, 101L, null, null));

        // when
        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);

        // then
        assertThat(answers).hasSize(2);
    }

    @Test
    @DisplayName("서술형 문항에 답변하면 TEXT로 Answer가 생성")
    void buildAnswers_TEXT() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.TEXT, false);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));

        List<AnswerSubmission> submissions = List.of(new AnswerSubmission(10L, null , "좋은 설문", null));

        // when
        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);

        // then
        assertThat(answers).hasSize(1);
        assertThat(answers.get(0).getTextAnswer()).isEqualTo("좋은 설문");
    }

    @Test
    @DisplayName("필수 문항에 답변이 없으면 예외")
    void buildAnswers_requiredNotAnswer() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.TEXT, true);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));

        List<AnswerSubmission> submissions = List.of();

        // when, then
        assertThatThrownBy(() -> answerFactory.buildAnswers(survey, response, submissions))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.REQUIRED_QUESTION_NOT_ANSWERED);
    }

    @Test
    @DisplayName("옵션이 해당 문항 소속이 아니면 예외")
    void buildAnswers_invalidOption() {
        Question question = createQuestion(10L, Question.QuestionType.SINGLE_CHOICE, true);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));
        when(optionRepository.existsByIdAndQuestionId(999L, 10L)).thenReturn(false);

        List<AnswerSubmission> submissions = List.of(new AnswerSubmission(10L, 999L, null ,null));

        // when, then
        assertThatThrownBy(() -> answerFactory.buildAnswers(survey, response, submissions))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_ANSWER_OPTION);
    }

    @Test
    @DisplayName("서술 옵션의 답이 500자 초과시 예외")
    void buildAnswers_textTooLong() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.TEXT, false);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));

        String longAnswer = "a".repeat(501);
        List<AnswerSubmission> submissions = List.of(new AnswerSubmission(10L, null, longAnswer,null));

        // when, then
        assertThatThrownBy(() -> answerFactory.buildAnswers(survey, response, submissions))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ANSWER_TEXT_TOO_LONG);
    }

    @Test
    @DisplayName("RATING은 점수가 1 ~ 5 범위를 넘어서면 예외")
    void buildAnswers_ratingOutOfRnage() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.RATING, false);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));

        List<AnswerSubmission> submissions = List.of(new AnswerSubmission(10L, null, null, 6));

        // when, then
        assertThatThrownBy(() -> answerFactory.buildAnswers(survey, response, submissions))
                .isInstanceOf(CustomException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_RATING_VALUE);
    }

    @Test
    @DisplayName("필수가 아닌 문항에 답견이 없으면 넘어감")
    void buildAnswers_optionalNotAnswered() {
        // given
        Question question = createQuestion(10L, Question.QuestionType.TEXT, false);
        when(questionRepository.findBySurveyIdOrderByOrderNum(1L)).thenReturn(List.of(question));
        List<AnswerSubmission> submissions = List.of();

        // when
        List<Answer> answers = answerFactory.buildAnswers(survey, response, submissions);

        // then
        assertThat(answers).isEmpty();
    }
}
