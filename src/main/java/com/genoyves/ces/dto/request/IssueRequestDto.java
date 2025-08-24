package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.IssueType;
import com.genoyves.ces.enums.Language;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class IssueRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Language is required")
    private Language language;

    @NotNull(message = "Issue type is required")
    private IssueType issueType;

    private String ticketId;

    private String category;

    private Boolean isPrivate = false;

    @NotNull(message = "Creator ID is required")
    private Long createdById;

    private Long assignedToId;


    @Valid
    private LocationRequestDto location;

    @Valid
    private List<AttachmentRequestDto> attachments;
}