package com.genoyves.ces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveySubmissionResponseDto {
    private Long id;
    private Long surveyId;
    private String surveyTitle;
    private Boolean isCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SurveyAnswerResponseDto> answers;
}
