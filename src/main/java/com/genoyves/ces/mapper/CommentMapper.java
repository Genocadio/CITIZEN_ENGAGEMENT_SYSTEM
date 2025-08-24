package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.CommentRequestDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.entity.Comment;
import com.genoyves.ces.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CommentMapper {

    private final UserMapper userMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Comment toEntity(CommentRequestDto dto) {
        Comment comment = new Comment();
        comment.setText(dto.getText());
        comment.setPrivate(dto.isPrivate());
        comment.setPostId(dto.getPostId());
        comment.setPostType(dto.getPostType());

        if (dto.getUserId() != null) {
            User user = new User();
            user.setId(dto.getUserId());
            comment.setUser(user);
        }

        return comment;
    }

    public CommentResponseDto toResponseDto(Comment comment, Long currentUserId) {
        CommentResponseDto dto = new CommentResponseDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getText());
        dto.setPostId(comment.getPostId());
        dto.setPostType(comment.getPostType());

        if (comment.getCreatedAt() != null) {
            dto.setCreatedAt(comment.getCreatedAt().format(FORMATTER));
        }

        if (comment.getUpdatedAt() != null) {
            dto.setUpdatedAt(comment.getUpdatedAt().format(FORMATTER));
        }

        if (comment.getUser() != null) {
            dto.setUser(userMapper.toResponseDto(comment.getUser()));
        }

        // Check if current user has voted
        boolean hasUpvoted = false;
        boolean hasDownvoted = false;
        if (currentUserId != null) {
            hasUpvoted = comment.getUpvotes().stream().anyMatch(user -> user.getId().equals(currentUserId));
            hasDownvoted = comment.getDownvotes().stream().anyMatch(user -> user.getId().equals(currentUserId));
        }
        dto.setHasUpvoted(hasUpvoted);
        dto.setHasDownvoted(hasDownvoted);

        // Set vote counts
        dto.setUpvotes(comment.getUpvotes().size());
        dto.setDownvotes(comment.getDownvotes().size());

        if (comment.getChildComments() != null && !comment.getChildComments().isEmpty()) {
            List<CommentResponseDto> childDtos = comment.getChildComments().stream()
                    .map(childComment -> toResponseDto(childComment, currentUserId))
                    .toList();
            dto.setChildren(childDtos);
        }

        return dto;
    }

    public void updateEntity(Comment comment, CommentRequestDto dto) {
        comment.setText(dto.getText());
        comment.setPrivate(dto.isPrivate());
    }
}