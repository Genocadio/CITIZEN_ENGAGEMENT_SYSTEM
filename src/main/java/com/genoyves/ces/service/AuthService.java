package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.LoginRequestDto;
import com.genoyves.ces.dto.request.TokenRefreshRequestDto;
import com.genoyves.ces.dto.request.UserRegistrationRequestDto;
import com.genoyves.ces.dto.response.AuthResponseDto;
import com.genoyves.ces.dto.response.TokenRefreshResponseDto;
import com.genoyves.ces.dto.response.UserResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.mapper.UserMapper;
import com.genoyves.ces.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthResponseDto register(UserRegistrationRequestDto request) {
        if (userService.findUserByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        if (request.getPhoneNumber() == null || request.getPhoneNumber().trim().isEmpty()) {
            throw new RuntimeException("Phone number is required");
        }

        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            throw new RuntimeException("At least one name is required");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setLastName(request.getLastName());
        user.setMiddleName(request.getMiddleName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setFirstName(request.getFirstName());
        user.setRole(Role.CITIZEN);

        UserResponseDto userResponse = userService.createUser(user);

        User savedUser = userService.findUserByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User registration failed"));

        String accessToken = jwtUtil.generateAccessToken(savedUser.getEmail(), savedUser.getRole().name(), savedUser.getId());
        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getEmail());

        return new AuthResponseDto(accessToken, refreshToken, userResponse);
    }

    public AuthResponseDto login(LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmailOrPhone(), request.getPassword())
        );

        User user = (User) authentication.getPrincipal();
        UserResponseDto userResponse = userMapper.toResponseDto(user);

        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name(), user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        return new AuthResponseDto(accessToken, refreshToken, userResponse);
    }

    public TokenRefreshResponseDto refreshToken(TokenRefreshRequestDto request) {
        String refreshToken = request.getRefreshToken();

        if (jwtUtil.isTokenExpired(refreshToken)) {
            throw new RuntimeException("Refresh token is expired");
        }

        String email = jwtUtil.extractUsername(refreshToken);
        User user = userService.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String newAccessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole().name(), user.getId());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        return new TokenRefreshResponseDto(newAccessToken, newRefreshToken);
    }
}