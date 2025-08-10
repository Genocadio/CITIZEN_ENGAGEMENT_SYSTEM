package com.genoyves.ces.dto.request;

import lombok.Data;

@Data
public class UserRegistrationRequestDto {
    private String email;
    private String password;
    private String phoneNumber;
    private String firstName;
}