package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Survey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {

    Page<Survey> findAllByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Survey> findAllByCreatorIdOrderByCreatedAtDesc(Long creatorId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Survey s WHERE s.creator.id = :creatorId")
    int countByCreatorId(@Param("creatorId") Long creatorId);
}
