package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SurveyQuestionRequestDto {
    @NotBlank(message = "Question text is required")
    private String questionText;

    @NotNull(message = "Question type is required")
    private QuestionType questionType;

    private Boolean isRequired = false;
    private Integer questionOrder;
    private List<String> options; // For choice questions
    private List<AttachmentRequestDto> attachments;
}
