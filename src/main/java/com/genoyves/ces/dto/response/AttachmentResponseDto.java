package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.AttachmentType;
import lombok.Data;

@Data
public class AttachmentResponseDto {
    private Long id;
    private String url;
    private AttachmentType type;
    private String description;
}