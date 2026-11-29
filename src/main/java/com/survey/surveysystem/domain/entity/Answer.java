package com.survey.surveysystem.domain.entity;

import com.survey.surveysystem.global.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Answer extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id")
    private SurveyResponse response;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id")
    private QuestionOption option;

    private String textAnswer;

    private Integer ratingValue;

    private Answer(SurveyResponse response, Question question, QuestionOption option, String textAnswer, Integer ratingValue) {
        this.response = response;
        this.question = question;
        this.option = option;
        this.textAnswer = textAnswer;
        this.ratingValue = ratingValue;
    }

    public static Answer createOptionAnswer(SurveyResponse response, Question question, QuestionOption option) {
        return new Answer(response, question, option, null, null);
    }

    public static Answer createTextAnswer(SurveyResponse response, Question question, String textAnswer) {
        return new Answer(response, question, null, textAnswer, null);
    }

    public static Answer createRatingAnswer(SurveyResponse response, Question question, Integer ratingValue) {
        return new Answer(response, question, null, null, ratingValue);
    }
}
