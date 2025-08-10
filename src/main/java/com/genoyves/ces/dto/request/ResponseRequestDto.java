package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ResponseRequestDto {

    @NotNull(message = "Post type is required")
    private PostType postType;

    @NotNull(message = "Post ID is required")
    private Long postId;

    private String message;

    private Language language;

    private boolean isPublic = true;

    private Status status;

    private List<AttachmentRequestDto> attachments;
}