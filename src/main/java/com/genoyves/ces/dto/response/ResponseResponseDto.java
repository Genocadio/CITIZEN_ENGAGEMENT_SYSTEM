package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Status;
import lombok.Data;

import java.util.List;

@Data
public class ResponseResponseDto {

    private Long id;
    private PostType postType;
    private Long postId;
    private UserResponseDto responder;
    private String message;
    private Language language;
    private boolean isPublic;
    private String createdAt;
    private Status status;
    private List<AttachmentResponseDto> attachments;
    private List<CommentResponseDto> comments;
    private List<ResponseResponseDto> children; // nullable
    private ResponseResponseDto parent;
    private int upvoteCount;
    private int downvoteCount;
    private boolean hasUpvoted;
    private boolean hasDownvoted;
    private double averageRating;
}