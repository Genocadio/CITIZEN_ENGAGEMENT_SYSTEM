package com.genoyves.ces.repository;

import com.genoyves.ces.entity.SurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, Long> {

    List<SurveyQuestion> findBySurveyIdOrderByQuestionOrder(Long surveyId);

    @Query("SELECT sq FROM SurveyQuestion sq WHERE sq.survey.id = :surveyId AND sq.isRequired = true")
    List<SurveyQuestion> findRequiredQuestionsBySurveyId(@Param("surveyId") Long surveyId);
}