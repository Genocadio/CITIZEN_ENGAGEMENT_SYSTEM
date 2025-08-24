package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.ResponseRequestDto;
import com.genoyves.ces.dto.response.ResponseResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.security.annotation.HasRole;
import com.genoyves.ces.service.ResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responses")
@RequiredArgsConstructor
public class ResponseController {

    private final ResponseService responseService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }

    @PostMapping
    public ResponseEntity<ResponseResponseDto> createResponse(
            @RequestBody ResponseRequestDto requestDto) {
        Long responderId = getCurrentUserId();
        ResponseResponseDto response = responseService.createResponse(requestDto, responderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseResponseDto> getResponse(
            @PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        ResponseResponseDto response = responseService.getResponseById(id, currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ResponseResponseDto>> getResponsesByPost(
            @RequestParam Long postId,
            @RequestParam PostType postType) {
        Long currentUserId     = getCurrentUserId();
        List<ResponseResponseDto> responses = responseService.getResponsesByPostId(postId, postType, currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseResponseDto> updateResponse(
            @PathVariable Long id,
            @RequestBody ResponseRequestDto requestDto) {
        Long currentUserId     = getCurrentUserId();
        ResponseResponseDto response = responseService.updateResponse(id, requestDto, currentUserId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @HasRole(Role.DISTRICT_LEADER)
    public ResponseEntity<Void> deleteResponse(
            @PathVariable Long id) {
        Long currentUserId     = getCurrentUserId();
        responseService.deleteResponse(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/rate")
    public ResponseEntity<ResponseResponseDto> rateResponse(
            @PathVariable Long id,
            @RequestParam int rating,
            @RequestParam(required = false) String feedbackComment) {
        Long currentUserId = getCurrentUserId();
        ResponseResponseDto response = responseService.rateResponse(id, currentUserId, rating, feedbackComment);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<ResponseResponseDto> toggleUpvote(
            @PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        ResponseResponseDto response = responseService.toggleUpvote(id, currentUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/downvote")
    public ResponseEntity<ResponseResponseDto> toggleDownvote(
            @PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        ResponseResponseDto response = responseService.toggleDownvote(id, currentUserId);
        return ResponseEntity.ok(response);
    }
}