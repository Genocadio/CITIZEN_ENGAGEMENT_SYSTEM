package com.genoyves.ces.repository;

import com.genoyves.ces.entity.SurveySubmission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SurveySubmissionRepository extends JpaRepository<SurveySubmission, Long> {

    boolean existsBySurveyIdAndUserId(Long surveyId, Long userId);

    Optional<SurveySubmission> findBySurveyIdAndUserId(Long surveyId, Long userId);

    Page<SurveySubmission> findAllBySurveyIdOrderByCreatedAtDesc(Long surveyId, Pageable pageable);

    int countBySurveyId(Long surveyId);

    int countBySurveyIdAndIsCompleted(Long surveyId, Boolean isCompleted);

    @Query("SELECT ss FROM SurveySubmission ss WHERE ss.user.id = :userId ORDER BY ss.createdAt DESC")
    Page<SurveySubmission> findAllByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);
}

