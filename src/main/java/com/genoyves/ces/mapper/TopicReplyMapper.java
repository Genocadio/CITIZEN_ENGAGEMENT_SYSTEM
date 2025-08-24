package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.TopicReplyRequestDto;
import com.genoyves.ces.dto.response.TopicReplyResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Topic;
import com.genoyves.ces.entity.TopicReply;
import com.genoyves.ces.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TopicReplyMapper {

    private final UserMapper userMapper;
    private final AttachmentMapper attachmentMapper;

    public TopicReply toEntity(TopicReplyRequestDto dto, User createdBy, Topic topic, TopicReply parentReply) {
        return TopicReply.builder()
                .description(dto.getDescription())
                .tags(dto.getTags())
                .language(dto.getLanguage())
                .createdBy(createdBy)
                .topic(topic)
                .parentReply(parentReply)
                .build();
    }

    public TopicReplyResponseDto toResponseDto(TopicReply reply, Long userId) {
        return toResponseDto(reply, null);
    }

    public TopicReplyResponseDto toResponseDto(TopicReply reply, List<Attachment> attachments, Long userId) {
        if (reply == null) {
            return null;
        }

        TopicReplyResponseDto dto = new TopicReplyResponseDto();
        dto.setId(reply.getId());
        dto.setDescription(reply.getDescription());
        dto.setTags(reply.getTags());
        dto.setCreatedBy(userMapper.toResponseDto(reply.getCreatedBy()));
        dto.setLanguage(reply.getLanguage());
        dto.setTopicId(reply.getTopic().getId());
        dto.setParentReplyId(reply.getParentReply() != null ? reply.getParentReply().getId() : null);
        dto.setCreatedAt(reply.getCreatedAt());
        dto.setUpdatedAt(reply.getUpdatedAt());
        dto.setReplyDepth(reply.getReplyDepth());

        // Map child replies
        if (reply.getChildReplies() != null) {
            dto.setChildReplies(reply.getChildReplies().stream()
                    .map(childReply -> toResponseDto(childReply, null, userId))
                    .collect(Collectors.toList()));
        }

        // Map attachments
        if (attachments != null) {
            dto.setAttachments(attachments.stream()
                    .map(attachmentMapper::toResponseDto)
                    .collect(Collectors.toList()));
        }

        // Set counts
        dto.setUpvoteCount(reply.getUpvotes() != null ? reply.getUpvotes().size() : 0);
        dto.setDownvoteCount(reply.getDownvotes() != null ? reply.getDownvotes().size() : 0);

        // Check if the user has voted
        boolean hasUpvoted = reply.getUpvotes() != null && reply.getUpvotes().stream().anyMatch(user -> user.getId().equals(userId));
        boolean hasDownvoted = reply.getDownvotes() != null && reply.getDownvotes().stream().anyMatch(user -> user.getId().equals(userId));
        dto.setHasUpvoted(hasUpvoted);
        dto.setHasDownvoted(hasDownvoted);
        return dto;
    }

    public void updateEntityFromDto(TopicReply reply, TopicReplyRequestDto dto) {
        reply.setDescription(dto.getDescription());
        reply.setTags(dto.getTags());
        reply.setLanguage(dto.getLanguage());
    }
}