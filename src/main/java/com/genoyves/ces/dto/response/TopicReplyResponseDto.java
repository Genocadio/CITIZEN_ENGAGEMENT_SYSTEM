package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.Language;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TopicReplyResponseDto {

    private Long id;
    private String description;
    private List<String> tags;
    private UserResponseDto createdBy;
    private Language language;
    private Long topicId;
    private Long parentReplyId;
    private List<TopicReplyResponseDto> childReplies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<AttachmentResponseDto> attachments;
    private int upvoteCount;
    private int downvoteCount;
    private int replyDepth;
    private boolean hasUpvoted;
    private boolean hasDownvoted;
}