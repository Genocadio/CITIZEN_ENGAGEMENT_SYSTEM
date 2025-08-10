package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.QuestionType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveyAnswerResponseDto {
    private Long id;
    private Long questionId;
    private String questionText;
    private QuestionType questionType;
    private Long selectedOptionId;
    private String selectedOptionText;
    private List<String> selectedOptionsText;
    private String textAnswer;
    private LocalDateTime answeredAt;
}
