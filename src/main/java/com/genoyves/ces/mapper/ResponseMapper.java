package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.ResponseRequestDto;
import com.genoyves.ces.dto.response.AttachmentResponseDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.dto.response.ResponseResponseDto;
import com.genoyves.ces.entity.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ResponseMapper {

    private final UserMapper userMapper;
    private final AttachmentMapper attachmentMapper;
    private final CommentMapper commentMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Response toEntity(ResponseRequestDto dto) {
        Response response = new Response();
        response.setPostType(dto.getPostType());
        response.setPostId(dto.getPostId());
        response.setMessage(dto.getMessage());
        response.setLanguage(dto.getLanguage());
        response.setPublic(dto.isPublic());
        response.setStatus(dto.getStatus());
        return response;
    }

    public ResponseResponseDto toResponseDto(Response response, Long currentUserId) {
        ResponseResponseDto dto = new ResponseResponseDto();
        dto.setId(response.getId());
        dto.setPostType(response.getPostType());
        dto.setPostId(response.getPostId());
        dto.setMessage(response.getMessage());
        dto.setLanguage(response.getLanguage());
        dto.setPublic(response.isPublic());
        dto.setStatus(response.getStatus());

        if (response.getCreatedAt() != null) {
            dto.setCreatedAt(response.getCreatedAt().format(FORMATTER));
        }

        if (response.getResponder() != null) {
            dto.setResponder(userMapper.toResponseDto(response.getResponder()));
        }

        if (response.getAttachments() != null && !response.getAttachments().isEmpty()) {
            List<AttachmentResponseDto> attachmentDtos = response.getAttachments().stream()
                    .map(attachmentMapper::toResponseDto)
                    .toList();
            dto.setAttachments(attachmentDtos);
        }

        if (response.getComments() != null && !response.getComments().isEmpty()) {
            List<CommentResponseDto> commentDtos = response.getComments().stream()
                    .map(comment -> commentMapper.toResponseDto(comment, currentUserId))
                    .toList();
            dto.setComments(commentDtos);
        }

        dto.setUpvoteCount(response.getUpvotes().size());
        dto.setDownvoteCount(response.getDownvotes().size());

        if (currentUserId != null) {
            dto.setHasUpvoted(response.getUpvotes().stream()
                    .anyMatch(user -> user.getId().equals(currentUserId)));
            dto.setHasDownvoted(response.getDownvotes().stream()
                    .anyMatch(user -> user.getId().equals(currentUserId)));
        }

        return dto;
    }

    public void updateEntity(Response response, ResponseRequestDto dto) {
        response.setMessage(dto.getMessage());
        response.setLanguage(dto.getLanguage());
        response.setPublic(dto.isPublic());
        response.setStatus(dto.getStatus());
    }
}