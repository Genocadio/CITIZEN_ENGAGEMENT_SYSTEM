package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateSurveyRequestDto {
    @NotBlank(message = "Survey title is required")
    private String title;

    private String description;

    @NotEmpty(message = "Survey must have at least one question")
    private List<SurveyQuestionRequestDto> questions;

    private LocalDateTime expiresAt;
}

