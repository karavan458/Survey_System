package com.survey.surveysystem.domain.repository.response;

import com.survey.surveysystem.domain.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    List<Answer> findByResponseId(Long responseId);
    void deleteByResponseId(Long responseId);
}
