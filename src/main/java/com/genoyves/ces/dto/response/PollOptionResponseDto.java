package com.genoyves.ces.dto.response;

import lombok.Data;

@Data
public class PollOptionResponseDto {
    private Long id;
    private String optionText;
    private int voteCount;
    private double percentage;
}
