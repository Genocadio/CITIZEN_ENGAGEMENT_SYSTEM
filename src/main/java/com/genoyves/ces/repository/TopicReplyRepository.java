package com.genoyves.ces.repository;

import com.genoyves.ces.entity.TopicReply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicReplyRepository extends JpaRepository<TopicReply, Long> {

    @Query("SELECT tr FROM TopicReply tr WHERE tr.topic.id = :topicId AND tr.parentReply IS NULL ORDER BY tr.createdAt DESC")
    Page<TopicReply> findTopLevelRepliesByTopicId(@Param("topicId") Long topicId, Pageable pageable);

    @Query("SELECT tr FROM TopicReply tr WHERE tr.parentReply.id = :parentReplyId ORDER BY tr.createdAt ASC")
    List<TopicReply> findChildRepliesByParentId(@Param("parentReplyId") Long parentReplyId);

    @Query("SELECT tr FROM TopicReply tr WHERE tr.topic.id = :topicId")
    List<TopicReply> findAllByTopicId(@Param("topicId") Long topicId);

    @Query("SELECT tr FROM TopicReply tr WHERE tr.createdBy.id = :userId ORDER BY tr.createdAt DESC")
    Page<TopicReply> findByCreatedByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(tr) FROM TopicReply tr WHERE tr.topic.id = :topicId")
    long countByTopicId(@Param("topicId") Long topicId);

    @Query("SELECT tr FROM TopicReply tr LEFT JOIN FETCH tr.createdBy LEFT JOIN FETCH tr.topic WHERE tr.id = :id")
    Optional<TopicReply> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT tr FROM TopicReply tr WHERE tr.topic.id = :topicId AND tr.parentReply IS NULL ORDER BY SIZE(tr.upvotes) DESC")
    Page<TopicReply> findTopLevelRepliesByTopicIdOrderByUpvotes(@Param("topicId") Long topicId, Pageable pageable);
}