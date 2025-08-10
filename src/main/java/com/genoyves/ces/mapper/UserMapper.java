package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.response.UserResponseDto;
import com.genoyves.ces.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final LocationMapper locationMapper;

    public UserResponseDto toResponseDto(User user) {
        if (user == null) {
            return null;
        }

        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setMiddleName(user.getMiddleName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setEmail(user.getEmail());
        dto.setProfileUrl(user.getProfileUrl());
        dto.setRole(user.getRole());
        dto.setLocation(locationMapper.toResponseDto(user.getLocation()));

        return dto;
    }
}