package com.genoyves.ces.dto.request;

import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.Role;
import lombok.Data;

@Data
public class UserRegistrationRequestDto {
    private String email;
    private String password;
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private String middleName;
    private Language language;
    private Role role;
}