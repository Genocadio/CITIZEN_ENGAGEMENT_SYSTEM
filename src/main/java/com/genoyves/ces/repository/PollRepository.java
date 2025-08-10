package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Poll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PollRepository extends JpaRepository<Poll, Long> {

    Page<Poll> findAllByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Poll> findAllByCreatorIdOrderByCreatedAtDesc(Long creatorId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Poll p WHERE p.creator.id = :creatorId")
    int countByCreatorId(@Param("creatorId") Long creatorId);
}
