package com.genoyves.ces.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SurveyAnswerRequestDto {
    @NotNull(message = "Question ID is required")
    private Long questionId;

    // For single choice
    private Long selectedOptionId;

    // For multiple choice (list of option IDs)
    private List<Long> selectedOptionIds;

    // For text input
    private String textAnswer;
}
