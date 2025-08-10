package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TopicRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    private List<String> tags;

    @NotNull(message = "Language is required")
    private Language language;

    private LocationRequestDto fucusLocation;

    private List<Long> taggedUserIds;

    private List<AttachmentRequestDto> attachments;
}