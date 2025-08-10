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

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }

    public CommentResponseDto createComment(CommentRequestDto requestDto) {
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = commentMapper.toEntity(requestDto);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);

        Long currentUserId = getCurrentUserId();

        // Update parent entity's comments list
        switch (requestDto.getPostType()) {
            case ISSUE:
                Issue issue = issueRepository.findById(requestDto.getPostId())
                        .orElseThrow(() -> new RuntimeException("Issue not found"));
                issue.getComments().add(savedComment);
                issueRepository.save(issue);
                break;
            case RESPONSE:
                Response response = responseRepository.findById(requestDto.getPostId())
                        .orElseThrow(() -> new RuntimeException("Response not found"));
                response.getComments().add(savedComment);
                responseRepository.save(response);
                break;
            case COMMENT:
                Comment parentComment = commentRepository.findById(requestDto.getPostId())
                        .orElseThrow(() -> new RuntimeException("Parent comment not found"));
                savedComment.setParentComment(parentComment);
                commentRepository.save(savedComment);
                break;
        }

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

        // Remove from parent entity's comments list
        switch (comment.getPostType()) {
            case ISSUE:
                Issue issue = issueRepository.findById(comment.getPostId())
                        .orElseThrow(() -> new RuntimeException("Issue not found"));
                issue.getComments().remove(comment);
                issueRepository.save(issue);
                break;
            case RESPONSE:
                Response response = responseRepository.findById(comment.getPostId())
                        .orElseThrow(() -> new RuntimeException("Response not found"));
                response.getComments().remove(comment);
                responseRepository.save(response);
                break;
        }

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
}