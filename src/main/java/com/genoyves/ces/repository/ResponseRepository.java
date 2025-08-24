package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Response;
import com.genoyves.ces.enums.PostType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long> {

    List<Response> findByPostIdAndPostTypeAndIsPublicTrue(Long postId, PostType postType);

    @Query("SELECT r FROM Response r WHERE r.postId = :postId AND r.postType = :postType AND " +
           "(r.isPublic = true OR r.responder.id = :userId)")
    List<Response> findVisibleResponsesByPostIdAndPostTypeForUser(
            @Param("postId") Long postId,
            @Param("postType") PostType postType,
            @Param("userId") Long userId);

    List<Response> findByResponderIdOrderByCreatedAtDesc(Long responderId);

    @Query("SELECT r FROM Response r WHERE r.postType = :postType ORDER BY r.createdAt DESC")
    List<Response> findByPostTypeOrderByCreatedAtDesc(@Param("postType") PostType postType);
    @Query("SELECT COUNT(r) FROM Response r WHERE r.responder.id = :responderId")
    long countByResponderId(@Param("responderId") Long responderId);

    @Query("SELECT COUNT(r) FROM Response r WHERE r.responder.id = :responderId AND r.createdAt > :date")
    long countByResponderIdAndCreatedAtAfter(@Param("responderId") Long responderId, @Param("date") LocalDateTime date);

    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, i.createdAt, r.createdAt)) " +
            "FROM Response r JOIN Issue i ON r.postId = i.id " +
            "WHERE r.responder.id = :userId AND r.postType = 'ISSUE'")
    Double calculateAverageResponseTimeByUser(@Param("userId") Long userId);
    @Query("SELECT r FROM Response r WHERE r.postId = :postId AND r.postType = :postType ORDER BY r.createdAt DESC")
    List<Response> findByPostIdAndPostTypeOrderByCreatedAtDesc(@Param("postId") Long postId,
                                                               @Param("postType") PostType postType);
}