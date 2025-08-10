package com.genoyves.ces.repository;

import com.genoyves.ces.entity.SurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, Long> {

    List<SurveyAnswer> findBySubmissionIdOrderByQuestionQuestionOrder(Long submissionId);

    int countByQuestionId(Long questionId);

    int countBySelectedOptionId(Long selectedOptionId);

    @Query("SELECT COUNT(sa) FROM SurveyAnswer sa WHERE sa.question.id = :questionId AND sa.selectedOptions LIKE %:optionId%")
    int countByQuestionIdAndSelectedOptionsContaining(@Param("questionId") Long questionId, @Param("optionId") String optionId);

    @Query("SELECT sa.textAnswer FROM SurveyAnswer sa WHERE sa.question.id = :questionId AND sa.textAnswer IS NOT NULL")
    List<String> findTextAnswersByQuestionId(@Param("questionId") Long questionId);

    @Modifying
    @Query("DELETE FROM SurveyAnswer sa WHERE sa.submission.id = :submissionId")
    void deleteBySubmissionId(@Param("submissionId") Long submissionId);
}
