package com.genoyves.ces.dto.request;

import lombok.Data;

@Data
public class UserUpdateRequestDto {
    private String firstName;
    private String lastName;
    private String middleName;
    private String phoneNumber;
    private String profileUrl;
    private LocationRequestDto location;
}