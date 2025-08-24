package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.CommentRequestDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }

    @PostMapping
    public ResponseEntity<CommentResponseDto> createComment(@RequestBody CommentRequestDto requestDto) {
        Long currentUserId = getCurrentUserId();
        requestDto.setUserId(currentUserId);
        CommentResponseDto comment = commentService.createComment(requestDto);
        return ResponseEntity.ok(comment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentResponseDto> getComment(@PathVariable Long id) {
        CommentResponseDto comment = commentService.getCommentById(id);
        return ResponseEntity.ok(comment);
    }

    @GetMapping
    public ResponseEntity<Page<CommentResponseDto>> getCommentsByPostPaginated(
            @RequestParam Long postId,
            @RequestParam PostType postType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Long currentUserId = getCurrentUserId();
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CommentResponseDto> comments = commentService.getCommentsByPostIdPaginated(postId, postType, currentUserId, pageable);
        return ResponseEntity.ok(comments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentResponseDto> updateComment(
            @PathVariable Long id,
            @RequestBody CommentRequestDto requestDto) {
        Long currentUserId = getCurrentUserId();
        CommentResponseDto comment = commentService.updateComment(id, requestDto, currentUserId);
        return ResponseEntity.ok(comment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        commentService.deleteComment(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    // NEW: Upvote endpoints
    @PostMapping("/{id}/upvote")
    public ResponseEntity<CommentResponseDto> upvoteComment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        CommentResponseDto comment = commentService.upvoteComment(id, currentUserId);
        return ResponseEntity.ok(comment);
    }

    @DeleteMapping("/{id}/upvote")
    public ResponseEntity<CommentResponseDto> removeUpvoteComment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        CommentResponseDto comment = commentService.removeUpvoteComment(id, currentUserId);
        return ResponseEntity.ok(comment);
    }

    // NEW: Downvote endpoints
    @PostMapping("/{id}/downvote")
    public ResponseEntity<CommentResponseDto> downvoteComment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        CommentResponseDto comment = commentService.downvoteComment(id, currentUserId);
        return ResponseEntity.ok(comment);
    }

    @DeleteMapping("/{id}/downvote")
    public ResponseEntity<CommentResponseDto> removeDownvoteComment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        CommentResponseDto comment = commentService.removeDownvoteComment(id, currentUserId);
        return ResponseEntity.ok(comment);
    }
}