package com.genoyves.ces.controller;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.dto.request.CommentRequestDto;
import com.genoyves.ces.enums.IssueStatus;
import com.genoyves.ces.enums.Level;
import com.genoyves.ces.enums.Urgency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    @GetMapping("/{id}/comments")
    public ResponseEntity<Page<CommentResponseDto>> getCommentsForIssue(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Long currentUserId = getCurrentUserId();
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CommentResponseDto> comments = commentService.getCommentsByPostIdPaginated(id, PostType.ISSUE, currentUserId, pageable);
        return ResponseEntity.ok(comments);
    }

    @GetMapping
    public ResponseEntity<Page<IssueResponseDto>> getAllIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Long currentUserId = getCurrentUserId();

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<IssueResponseDto> issues = issueService.getAllIssues(currentUserId, pageable);

        return ResponseEntity.ok(issues);
    }

    // NEW: Like endpoints for issues
    @PostMapping("/{id}/like")
    public ResponseEntity<IssueResponseDto> likeIssue(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto issue = issueService.likeIssue(id, currentUserId);
        return ResponseEntity.ok(issue);
    }

    @DeleteMapping("/{id}/like")
    public ResponseEntity<IssueResponseDto> unlikeIssue(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto issue = issueService.unlikeIssue(id, currentUserId);
        return ResponseEntity.ok(issue);
    }

    @PatchMapping("/{id}/urgency")
    public ResponseEntity<IssueResponseDto> updateUrgency(@PathVariable Long id, @RequestParam Urgency urgency) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updated = issueService.updateUrgency(id, urgency, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/escalate")
    public ResponseEntity<IssueResponseDto> escalateLevel(@PathVariable Long id, @RequestParam Level level, @RequestParam(required = false) Long userId) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updated = issueService.escalateLevel(id, level, userId, currentUserId);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<IssueResponseDto>> searchIssues(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Long currentUserId = getCurrentUserId();
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<IssueResponseDto> issues = issueService.searchIssues(query, currentUserId, pageable);
        return ResponseEntity.ok(issues);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<IssueResponseDto> updateIssueStatus(@PathVariable Long id, @RequestParam IssueStatus status) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto updatedIssue = issueService.updateIssueStatus(id, status, currentUserId);
        return ResponseEntity.ok(updatedIssue);
    }

    @PostMapping("/{id}/follow")
    public ResponseEntity<IssueResponseDto> toggleFollowIssue(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        IssueResponseDto issue = issueService.toggleFollowIssue(id, currentUserId);
        return ResponseEntity.ok(issue);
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


}