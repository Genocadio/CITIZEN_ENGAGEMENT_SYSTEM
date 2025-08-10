package com.genoyves.ces.dto.response;

import lombok.Data;

@Data
public class OptionStatsDto {
    private Long optionId;
    private String optionText;
    private int count;
    private double percentage;
}
