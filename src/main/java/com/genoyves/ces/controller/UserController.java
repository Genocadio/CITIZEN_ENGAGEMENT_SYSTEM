package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.UserProfileCompletionRequestDto;
import com.genoyves.ces.dto.request.UserRegistrationRequestDto;
import com.genoyves.ces.dto.request.UserUpdateRequestDto;
import com.genoyves.ces.dto.response.UserResponseDto;
import com.genoyves.ces.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @PutMapping("/{id}/complete-profile")
    public ResponseEntity<UserResponseDto> completeProfile(
            @PathVariable Long id,
            @RequestBody UserProfileCompletionRequestDto request) {
        try {
            UserResponseDto user = userService.completeProfile(id, request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/leaders")
    public ResponseEntity<Page<UserResponseDto>> searchLeaders(
            @RequestParam(required = false, defaultValue = "") String name,
            Pageable pageable) {
        Page<UserResponseDto> leaders = userService.searchLeaders(name, pageable);
        return ResponseEntity.ok(leaders);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateRequestDto request) {
        try {
            UserResponseDto user = userService.updateUser(id, request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}