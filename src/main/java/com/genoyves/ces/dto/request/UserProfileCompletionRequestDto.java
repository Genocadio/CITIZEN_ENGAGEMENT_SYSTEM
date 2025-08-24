package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.Level;
import lombok.Data;

@Data
public class UserProfileCompletionRequestDto {
    private String profileUrl;
    private Level level;
    private LocationRequestDto location;
}