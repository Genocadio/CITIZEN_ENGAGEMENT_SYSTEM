package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Comment;
import com.genoyves.ces.enums.PostType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostIdAndPostTypeAndParentCommentIsNull(Long postId, PostType postType);

    List<Comment> findByPostIdAndPostType(Long postId, PostType postType);

    List<Comment> findByUserId(Long userId);

    @Query("SELECT c FROM Comment c WHERE c.postId = :postId AND c.postType = :postType AND c.isPrivate = false AND c.parentComment IS NULL")
    Page<Comment> findPublicRootCommentsByPostIdAndPostType(@Param("postId") Long postId, @Param("postType") PostType postType, Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.postId = :postId AND c.postType = :postType AND (c.isPrivate = false OR c.user.id = :userId) AND c.parentComment IS NULL")
    Page<Comment> findVisibleRootCommentsByPostIdAndPostTypeForUser(@Param("postId") Long postId, @Param("postType") PostType postType, @Param("userId") Long userId, Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.postId = :postId AND c.postType = :postType AND c.isPrivate = false")
    List<Comment> findPublicCommentsByPostIdAndPostType(@Param("postId") Long postId, @Param("postType") PostType postType);

    @Query("SELECT c FROM Comment c WHERE c.postId = :postId AND c.postType = :postType AND (c.isPrivate = false OR c.user.id = :userId)")
    List<Comment> findVisibleCommentsByPostIdAndPostTypeForUser(@Param("postId") Long postId, @Param("postType") PostType postType, @Param("userId") Long userId);
}