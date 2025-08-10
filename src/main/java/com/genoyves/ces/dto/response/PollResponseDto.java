package com.genoyves.ces.dto.response;


import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PollResponseDto {
    private Long id;
    private String title;
    private String description;
    private String creatorName;
    private Boolean isActive;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private List<PollOptionResponseDto> options;
    private boolean hasUserResponded;
    private Long userSelectedOptionId;
    private int totalResponses;
}

