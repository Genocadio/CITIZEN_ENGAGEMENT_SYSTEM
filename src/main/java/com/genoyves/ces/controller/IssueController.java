package com.genoyves.ces.controller;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.dto.request.CommentRequestDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.genoyves.ces.dto.request.IssueRequestDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.dto.response.IssueResponseDto;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.service.CommentService;
import com.genoyves.ces.service.IssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.genoyves.ces.dto.request.LinkIssueRequestDto;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;
    private final CommentService commentService;

    @PostMapping("/{id}/link")
    public ResponseEntity<IssueResponseDto> linkIssue(@PathVariable Long id,
                                                      @Valid @RequestBody LinkIssueRequestDto linkRequest) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updatedIssue = issueService.linkIssue(id, linkRequest, currentUserId);
        return ResponseEntity.ok(updatedIssue);
    }

    @DeleteMapping("/{id}/link/{linkedIssueId}")
    public ResponseEntity<IssueResponseDto> unlinkIssue(@PathVariable Long id,
                                                        @PathVariable Long linkedIssueId) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updatedIssue = issueService.unlinkIssue(id, linkedIssueId, currentUserId);
        return ResponseEntity.ok(updatedIssue);
    }

    @PostMapping
    public ResponseEntity<IssueResponseDto> createIssue(@Valid @RequestBody IssueRequestDto requestDto) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto createdIssue = issueService.createIssue(requestDto, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdIssue);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IssueResponseDto> updateIssue(@PathVariable Long id,
                                                        @Valid @RequestBody IssueRequestDto requestDto) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updatedIssue = issueService.updateIssue(id, requestDto, currentUserId);
        return ResponseEntity.ok(updatedIssue);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long id) {
        issueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueResponseDto> getIssueById(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto issue = issueService.getIssueById(id, currentUserId);
        return ResponseEntity.ok(issue);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponseDto> addCommentToIssue(@PathVariable Long id,
                                                                @Valid @RequestBody CommentRequestDto requestDto) {
        Long currentUserId = getCurrentUserId();
        requestDto.setPostId(id);
        requestDto.setPostType(PostType.ISSUE);
        requestDto.setUserId(currentUserId);

        CommentResponseDto comment = commentService.createComment(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @DeleteMapping("/{issueId}/comments/{commentId}")
    public ResponseEntity<Void> deleteCommentFromIssue(@PathVariable Long issueId,
                                                       @PathVariable Long commentId) {
        Long currentUserId = getCurrentUserId();
        commentService.deleteComment(commentId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<IssueResponseDto>> getAllIssues() {
        Long currentUserId = getCurrentUserId();
        List<IssueResponseDto> issues = issueService.getAllIssues(currentUserId);
        return ResponseEntity.ok(issues);
    }

    // Helper method to get current user ID from Spring Security Context
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }

    // Alternative helper method to get full User object if needed
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }

        throw new RuntimeException("No authenticated user found");
    }
}