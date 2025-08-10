package com.genoyves.ces.dto.request;

import lombok.Data;

@Data
public class UserProfileCompletionRequestDto {
    private String lastName;
    private String middleName;
    private String profileUrl;
    private LocationRequestDto location;
}