package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TopicReplyRequestDto {

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    private List<String> tags;

    @NotNull(message = "Language is required")
    private Language language;

    @NotNull(message = "Topic ID is required")
    private Long topicId;

    private Long parentReplyId;

    private List<AttachmentRequestDto> attachments;
}