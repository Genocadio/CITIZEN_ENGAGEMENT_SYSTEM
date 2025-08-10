package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class QuestionStatsDto {
    private Long questionId;
    private String questionText;
    private QuestionType questionType;
    private int totalAnswers;
    private List<OptionStatsDto> optionStats;
    private List<String> textAnswers; // For text questions
}
