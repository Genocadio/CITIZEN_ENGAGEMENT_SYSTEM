package com.genoyves.ces.dto.response;

import lombok.Data;

@Data
public class QuestionOptionResponseDto {
    private Long id;
    private String optionText;
    private Integer optionOrder;
}
