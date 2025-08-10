package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.Language;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class AnnouncementResponseDto {
    private Long id;
    private String title;
    private String description;
    private Language language;
    private int viewCount;
    private boolean hasViewed;
    private Set<AttachmentResponseDto> attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime endTime;
    private boolean active;
}