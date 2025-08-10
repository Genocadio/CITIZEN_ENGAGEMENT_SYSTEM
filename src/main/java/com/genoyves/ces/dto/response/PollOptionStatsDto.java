package com.genoyves.ces.dto.response;

import lombok.Data;

@Data
public class PollOptionStatsDto {
    private Long optionId;
    private String optionText;
    private int voteCount;
    private double percentage;
}
