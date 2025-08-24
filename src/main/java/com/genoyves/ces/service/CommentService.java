package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.CommentRequestDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.entity.Comment;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.mapper.CommentMapper;
import com.genoyves.ces.repository.CommentRepository;
import com.genoyves.ces.repository.IssueRepository;
import com.genoyves.ces.repository.ResponseRepository;
import com.genoyves.ces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    private final IssueRepository issueRepository;
    private final ResponseRepository responseRepository;

    @Transactional(readOnly = true)
    public Page<CommentResponseDto> getCommentsByPostIdPaginated(Long postId, PostType postType, Long currentUserId, Pageable pageable) {
        Page<Comment> comments;
        if (currentUserId != null) {
            comments = commentRepository.findVisibleRootCommentsByPostIdAndPostTypeForUser(postId, postType, currentUserId, pageable);
        } else {
            comments = commentRepository.findPublicRootCommentsByPostIdAndPostType(postId, postType, pageable);
        }
        return comments.map(comment -> commentMapper.toResponseDto(comment, currentUserId));
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }

    public CommentResponseDto createComment(CommentRequestDto requestDto) {
        // Validate that the target post exists before creating the comment
        validatePostExists(requestDto.getPostId(), requestDto.getPostType());

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = commentMapper.toEntity(requestDto);
        if (comment.getPostType() == PostType.COMMENT) {
            Comment parentComment = commentRepository.findById(requestDto.getPostId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParentComment(parentComment);

        }
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);

        Long currentUserId = getCurrentUserId();

        // REMOVED: No longer need to manually update parent entity's comments list
        // since we removed the @JoinColumn foreign key constraint
        // The @Where clause will handle the association dynamically

        return commentMapper.toResponseDto(savedComment, currentUserId);
    }

    public CommentResponseDto updateComment(Long id, CommentRequestDto requestDto, Long currentUserId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(currentUserId)) {
            throw new RuntimeException("You can only update your own comments");
        }

        commentMapper.updateEntity(comment, requestDto);
        Comment updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(updatedComment, currentUserId);
    }

    public void deleteComment(Long id, Long currentUserId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getId().equals(currentUserId)) {
            throw new RuntimeException("You can only delete your own comments");
        }

        // REMOVED: No longer need to manually remove from parent entity's comments list
        // since we removed the @JoinColumn foreign key constraint

        commentRepository.delete(comment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDto> getCommentsByPostId(Long postId, PostType postType, Long currentUserId) {
        List<Comment> comments;

        if (currentUserId != null) {
            comments = commentRepository.findVisibleCommentsByPostIdAndPostTypeForUser(postId, postType, currentUserId);
        } else {
            comments = commentRepository.findPublicCommentsByPostIdAndPostType(postId, postType);
        }

        return comments.stream()
                .filter(comment -> comment.getParentComment() == null)
                .map(comment -> commentMapper.toResponseDto(comment, currentUserId))
                .toList();
    }

    @Transactional(readOnly = true)
    public CommentResponseDto getCommentById(Long id) {
        Long currentUserId = getCurrentUserId();
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        return commentMapper.toResponseDto(comment, currentUserId);
    }

    // NEW: Upvote methods
    public CommentResponseDto upvoteComment(Long commentId, Long currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove from downvotes if exists
        comment.getDownvotes().remove(user);

        // Add to upvotes
        comment.getUpvotes().add(user);

        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(savedComment, currentUserId);
    }

    public CommentResponseDto removeUpvoteComment(Long commentId, Long currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove from upvotes
        comment.getUpvotes().remove(user);

        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(savedComment, currentUserId);
    }

    // NEW: Downvote methods
    public CommentResponseDto downvoteComment(Long commentId, Long currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove from upvotes if exists
        comment.getUpvotes().remove(user);

        // Add to downvotes
        comment.getDownvotes().add(user);

        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(savedComment, currentUserId);
    }

    public CommentResponseDto removeDownvoteComment(Long commentId, Long currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove from downvotes
        comment.getDownvotes().remove(user);

        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(savedComment, currentUserId);
    }

    // Helper method to validate that the target post exists
    private void validatePostExists(Long postId, PostType postType) {
        switch (postType) {
            case ISSUE:
                if (!issueRepository.existsById(postId)) {
                    throw new RuntimeException("Issue with id " + postId + " not found");
                }
                break;
            case RESPONSE:
                if (!responseRepository.existsById(postId)) {
                    throw new RuntimeException("Response with id " + postId + " not found");
                }
                break;
            case COMMENT:
                if (!commentRepository.existsById(postId)) {
                    throw new RuntimeException("Parent comment with id " + postId + " not found");
                }
                break;
            default:
                throw new RuntimeException("Unsupported post type: " + postType);
        }
    }
}