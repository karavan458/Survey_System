package com.survey.surveysystem.domain.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SurveyCloseScheduler {

    private final SurveyService surveyService;

    @Scheduled(cron = "0 0 0 * * *")
    public void closeExpiredSurveys() {
        surveyService.closeExpiredSurveys();
    }
}
