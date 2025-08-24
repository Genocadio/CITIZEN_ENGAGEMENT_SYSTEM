package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.TopicRequestDto;
import com.genoyves.ces.dto.response.TopicResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Topic;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TopicMapper {

    private final UserMapper userMapper;
    private final LocationMapper locationMapper;
    private final AttachmentMapper attachmentMapper;

    public Topic toEntity(TopicRequestDto dto, User createdBy) {
        Topic topic = Topic.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .tags(dto.getTags())
                .language(dto.getLanguage())
                .createdBy(createdBy)
                .build();

        if (dto.getFucusLocation() != null) {
            topic.setFocusLocation(locationMapper.toEntity(dto.getFucusLocation()));
        }

        return topic;
    }

    public TopicResponseDto toResponseDto(Topic topic, Long userId) {
        return toResponseDto(topic, null, userId);
    }

    public TopicResponseDto toResponseDto(Topic topic, List<Attachment> attachments, Long userId) {
        if (topic == null) {
            return null;
        }

        TopicResponseDto dto = new TopicResponseDto();
        dto.setId(topic.getId());
        dto.setTitle(topic.getTitle());
        dto.setDescription(topic.getDescription());
        dto.setTags(topic.getTags());
        dto.setCreatedBy(userMapper.toResponseDto(topic.getCreatedBy()));
        dto.setLanguage(topic.getLanguage());
        dto.setFocusLocation(locationMapper.toResponseDto(topic.getFocusLocation()));
        dto.setCreatedAt(topic.getCreatedAt());
        dto.setUpdatedAt(topic.getUpdatedAt());
        dto.setFocusLevel(topic.getFocusLevel());
        dto.setHasRegionalFocus(topic.hasRegionalFocus());

        // Map tagged users
        if (topic.getTaggedUsers() != null) {
            dto.setTaggedUsers(topic.getTaggedUsers().stream()
                    .map(userMapper::toResponseDto)
                    .collect(Collectors.toList()));
        }

        boolean hasUpvoted = topic.getUpvotes() != null && topic.getUpvotes().stream().anyMatch(u -> u.getId().equals(userId));
        boolean hasDownvoted = topic.getDownvotes() != null && topic.getDownvotes().stream().anyMatch(u -> u.getId().equals(userId));
        dto.setHasUpvoted(hasUpvoted);
        dto.setHasDownvoted(hasDownvoted);
        // Map attachments
        if (attachments != null) {
            dto.setAttachments(attachments.stream()
                    .map(attachmentMapper::toResponseDto)
                    .collect(Collectors.toList()));
        }

        // Set counts
        dto.setUpvoteCount(topic.getUpvotes() != null ? topic.getUpvotes().size() : 0);
        dto.setDownvoteCount(topic.getDownvotes() != null ? topic.getDownvotes().size() : 0);
        dto.setFollowerCount(topic.getFollowers() != null ? topic.getFollowers().size() : 0);
        dto.setReplycount((int) topic.getTotalReplyCount());

        return dto;
    }

    public void updateEntityFromDto(Topic topic, TopicRequestDto dto) {
        topic.setTitle(dto.getTitle());
        topic.setDescription(dto.getDescription());
        topic.setTags(dto.getTags());
        topic.setLanguage(dto.getLanguage());

        if (dto.getFucusLocation() != null) {
            topic.setFocusLocation(locationMapper.toEntity(dto.getFucusLocation()));
        } else {
            topic.clearRegionalFocus();
        }
    }
}