package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.QuestionType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveyResponseDto {
    private Long id;
    private String title;
    private String description;
    private String creatorName;
    private Boolean isActive;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private List<SurveyQuestionResponseDto> questions;
    private boolean hasUserSubmitted;
    private int totalSubmissions;
}

