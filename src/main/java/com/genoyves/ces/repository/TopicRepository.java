package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Topic;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    Page<Topic> findByLanguage(Language language, Pageable pageable);

    Page<Topic> findByCreatedBy(User createdBy, Pageable pageable);

    @Query("SELECT t FROM Topic t WHERE t.title LIKE %:keyword% OR t.description LIKE %:keyword%")
    Page<Topic> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT t FROM Topic t JOIN t.tags tag WHERE tag IN :tags")
    Page<Topic> findByTagsIn(@Param("tags") List<String> tags, Pageable pageable);

    @Query("SELECT t FROM Topic t WHERE t.focusLocation.district = :district")
    Page<Topic> findByFocusLocationDistrict(@Param("district") String district, Pageable pageable);

    @Query("SELECT t FROM Topic t WHERE t.focusLocation IS NULL")
    Page<Topic> findByNoRegionalFocus(Pageable pageable);

    Optional<Topic> findByIdAndCreatedBy(Long id, User createdBy);

    @Query("SELECT COUNT(t) FROM Topic t WHERE t.createdBy.id = :userId")
    long countByCreatedById(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT tr.topic.id) FROM TopicReply tr WHERE tr.createdBy.id = :userId")
    long countTopicsWithRepliesByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT t.id) FROM Topic t JOIN t.followers f WHERE f.id = :userId")
    long countTopicsFollowedByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(u) FROM Topic t JOIN t.upvotes u WHERE t.createdBy.id = :userId")
    long countUpvotesForUserTopics(@Param("userId") Long userId);
}