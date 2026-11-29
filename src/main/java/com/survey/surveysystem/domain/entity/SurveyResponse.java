package com.survey.surveysystem.domain.entity;

import com.survey.surveysystem.global.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"survey_id", "respondent_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SurveyResponse extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id")
    private Survey survey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondent_id")
    private User respondent;

    private SurveyResponse(Survey survey, User respondent) {
        this.survey = survey;
        this.respondent = respondent;
    }

    public static SurveyResponse create(Survey survey, User respondent) {
        return new SurveyResponse(survey, respondent);
    }
}
