package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.Language;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class TopicResponseDto {
    private Long id;
    private String title;
    private String description;
    private List<String> tags;
    private UserResponseDto createdBy;
    private Language language;
    private LocationResponseDto focusLocation;
    private List<UserResponseDto> taggedUsers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String focusLevel;
    private LocationResponseDto location;
    private List<AttachmentResponseDto> attachments;
    private int upvoteCount;
    private int downvoteCount;
    private boolean hasUpvoted;
    private boolean hasDownvoted;
    private int followerCount;
    private boolean hasRegionalFocus;
    private int replycount;
}