package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.ResponseRequestDto;
import com.genoyves.ces.dto.response.AttachmentResponseDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.dto.response.ResponseResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.repository.AttachmentRepository;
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
    private final AttachmentRepository attachmentRepository;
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

    public ResponseResponseDto toResponseDto(Response response, List<Attachment> attachments, Long currentUserId) {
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

        // Map attachments from the parameter instead of the entity
        if (attachments != null && !attachments.isEmpty()) {
            List<AttachmentResponseDto> attachmentDtos = attachments.stream()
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

        // Map parent (minimal to avoid infinite recursion)
        if (response.getParent() != null) {
            ResponseResponseDto parentDto = new ResponseResponseDto();
            parentDto.setId(response.getParent().getId());
            parentDto.setMessage(response.getParent().getMessage());
            parentDto.setResponder(userMapper.toResponseDto(response.getParent().getResponder()));
            dto.setParent(parentDto);
        }

        // Map children recursively
        if (response.getChildren() != null && !response.getChildren().isEmpty()) {
            List<ResponseResponseDto> childrenDtos = response.getChildren().stream()
                    .map(child -> {
                        List<Attachment> childAttachments = attachmentRepository.findByParentIdAndParentType(child.getId(), PostType.RESPONSE);
                        return toResponseDto(child, childAttachments, currentUserId);
                    })
                    .toList();
            dto.setChildren(childrenDtos);
        }

        dto.setUpvoteCount(response.getUpvotes().size());
        dto.setDownvoteCount(response.getDownvotes().size());

        if (currentUserId != null) {
            dto.setHasUpvoted(response.getUpvotes().stream()
                    .anyMatch(user -> user.getId().equals(currentUserId)));
            dto.setHasDownvoted(response.getDownvotes().stream()
                    .anyMatch(user -> user.getId().equals(currentUserId)));
        }

        // FIX: Properly handle potential null from getAverageRating() and avoid unboxing
        if (response.getRatings() == null || response.getRatings().isEmpty()) {
            dto.setAverageRating(0.0);
        } else {
            dto.setAverageRating(response.getAverageRating());
        }

        return dto;
    }

    // Overloaded method for backward compatibility (fetches attachments internally)
    public ResponseResponseDto toResponseDto(Response response, Long currentUserId) {
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(response.getId(), PostType.RESPONSE);
        return toResponseDto(response, attachments, currentUserId);
    }

    public void updateEntity(Response response, ResponseRequestDto dto) {
        response.setMessage(dto.getMessage());
        response.setLanguage(dto.getLanguage());
        response.setPublic(dto.isPublic());
        response.setStatus(dto.getStatus());
    }
}