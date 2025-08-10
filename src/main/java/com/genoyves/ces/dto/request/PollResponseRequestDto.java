package com.genoyves.ces.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PollResponseRequestDto {
    @NotNull(message = "Poll ID is required")
    private Long pollId;

    @NotNull(message = "Selected option ID is required")
    private Long selectedOptionId;
}
