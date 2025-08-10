package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.LinkType;
import lombok.Data;

@Data
public class LinkedIssueDto {
    private Long id;
    private String title;
    private String category;
    private LinkType linkType;
    private UserResponseDto createdBy;
    private String createdAt;
}