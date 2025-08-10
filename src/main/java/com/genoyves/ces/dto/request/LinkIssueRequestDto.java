package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.LinkType;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class LinkIssueRequestDto {
    @NotNull
    private Long linkedIssueId;

    @NotNull
    private LinkType linkType;

    private String reason;
}