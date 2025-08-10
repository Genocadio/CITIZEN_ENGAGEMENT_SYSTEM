package com.genoyves.ces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveyStatsResponseDto {
    private Long surveyId;
    private String title;
    private int totalSubmissions;
    private int completedSubmissions;
    private List<QuestionStatsDto> questionStats;
    private LocalDateTime createdAt;
}
