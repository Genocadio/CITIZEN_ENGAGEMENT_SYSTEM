package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.PostType;
import lombok.Data;

import java.util.List;

@Data
public class CommentResponseDto {
    private Long id;
    private String content;
    private String createdAt;
    private String updatedAt;
    private Long postId;
    private PostType postType;
    private UserResponseDto user;
    private List<CommentResponseDto> children;
    private boolean hasUpvoted;
    private boolean hasDownvoted;
    private int upvotes;
    private int downvotes;
}
