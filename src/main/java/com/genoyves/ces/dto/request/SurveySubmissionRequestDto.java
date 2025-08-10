package com.genoyves.ces.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SurveySubmissionRequestDto {
    @NotNull(message = "Survey ID is required")
    private Long surveyId;

    @NotEmpty(message = "Survey answers are required")
    private List<SurveyAnswerRequestDto> answers;
}
