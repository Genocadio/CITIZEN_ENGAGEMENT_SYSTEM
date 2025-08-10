package com.genoyves.ces.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PollStatsResponseDto {
    private Long pollId;
    private String title;
    private int totalResponses;
    private List<PollOptionStatsDto> optionStats;
    private LocalDateTime createdAt;
}
