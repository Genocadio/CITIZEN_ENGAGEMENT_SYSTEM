package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class SurveyQuestionResponseDto {
    private Long id;
    private String questionText;
    private QuestionType questionType;
    private Boolean isRequired;
    private Integer questionOrder;
    private List<QuestionOptionResponseDto> options;
    private List<AttachmentResponseDto> attachments;
}
