package com.genoyves.ces.repository;

import com.genoyves.ces.entity.PollResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PollResponseRepository extends JpaRepository<PollResponse, Long> {

    boolean existsByPollIdAndUserId(Long pollId, Long userId);

    int countByPollId(Long pollId);

    int countBySelectedOptionId(Long selectedOptionId);

    @Query("SELECT pr.selectedOption.id FROM PollResponse pr WHERE pr.poll.id = :pollId AND pr.user.id = :userId")
    Long findSelectedOptionIdByPollIdAndUserId(@Param("pollId") Long pollId, @Param("userId") Long userId);
}
