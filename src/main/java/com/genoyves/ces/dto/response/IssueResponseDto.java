package com.genoyves.ces.dto.response;


import com.genoyves.ces.enums.IssueType;
import com.genoyves.ces.enums.Language;
import lombok.Data;

import java.util.List;

@Data
public class IssueResponseDto {
    private Long id;
    private String title;
    private String description;
    private Language language;
    private String category;
    private IssueType issueType;
    private String ticketId;
    private UserResponseDto createdBy;
    private UserResponseDto assignedTo;
    private LocationResponseDto location;
    private List<AttachmentResponseDto> attachments;
    private List<ResponseResponseDto> responses;
    private List<CommentResponseDto> comments;
    private IssueResponseDto parent;
    private List<IssueResponseDto> links;
    private int likes;
    private int followers;
    private boolean isLikedByUser;
    private boolean isFollowedByUser;
    private boolean isPrivate;
    private String createdAt;
    private String updatedAt;
}