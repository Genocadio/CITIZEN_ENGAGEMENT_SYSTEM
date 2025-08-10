package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.CommentRequestDto;
import com.genoyves.ces.dto.response.CommentResponseDto;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;


    @PostMapping
    public ResponseEntity<CommentResponseDto> createComment(@RequestBody CommentRequestDto requestDto) {
        CommentResponseDto comment = commentService.createComment(requestDto);
        return ResponseEntity.ok(comment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentResponseDto> getComment(@PathVariable Long id) {
        CommentResponseDto comment = commentService.getCommentById(id);
        return ResponseEntity.ok(comment);
    }

    @GetMapping
    public ResponseEntity<List<CommentResponseDto>> getCommentsByPost(
            @RequestParam Long postId,
            @RequestParam PostType postType,
            @RequestParam(required = false) Long currentUserId) {
        List<CommentResponseDto> comments = commentService.getCommentsByPostId(postId, postType, currentUserId);
        return ResponseEntity.ok(comments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentResponseDto> updateComment(
            @PathVariable Long id,
            @RequestBody CommentRequestDto requestDto,
            @RequestParam Long currentUserId) {
        CommentResponseDto comment = commentService.updateComment(id, requestDto, currentUserId);
        return ResponseEntity.ok(comment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long id,
            @RequestParam Long currentUserId) {
        commentService.deleteComment(id, currentUserId);
        return ResponseEntity.noContent().build();
    }
}