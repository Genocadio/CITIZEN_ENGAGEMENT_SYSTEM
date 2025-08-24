package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.TopicReplyRequestDto;
import com.genoyves.ces.dto.response.TopicReplyResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.service.TopicReplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/topic-replies")
@RequiredArgsConstructor
@Slf4j
public class TopicReplyController {

    private final TopicReplyService topicReplyService;

    /**
     * Create a new topic reply
     */
    @PostMapping
    public ResponseEntity<TopicReplyResponseDto> createReply(
            @Valid @RequestBody TopicReplyRequestDto requestDto) {

        log.info("Creating topic reply for topic: {}", requestDto.getTopicId());
        Long userId = getUserIdFromAuthentication();

        TopicReplyResponseDto response = topicReplyService.createReply(requestDto, userId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get a specific topic reply by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TopicReplyResponseDto> getReplyById(@PathVariable Long id) {
        log.info("Fetching topic reply with id: {}", id);
        Long userId = getUserIdFromAuthentication();

        TopicReplyResponseDto response = topicReplyService.getReplyById(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get top-level replies for a specific topic with pagination
     */
    @GetMapping("/topic/{topicId}")
    public ResponseEntity<Page<TopicReplyResponseDto>> getTopLevelRepliesByTopicId(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        log.info("Fetching top-level replies for topic: {} with pagination - page: {}, size: {}",
                topicId, page, size);

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Long userId = getUserIdFromAuthentication();

        Page<TopicReplyResponseDto> responses = topicReplyService.getTopLevelRepliesByTopicId(topicId, pageable, userId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Get top-level replies for a specific topic ordered by upvotes with pagination
     */
    @GetMapping("/topic/{topicId}/top")
    public ResponseEntity<Page<TopicReplyResponseDto>> getTopLevelRepliesByTopicIdOrderByUpvotes(
            @PathVariable Long topicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Fetching top-level replies for topic: {} ordered by upvotes - page: {}, size: {}",
                topicId, page, size);
        Long userId = getUserIdFromAuthentication();

        Pageable pageable = PageRequest.of(page, size);
        Page<TopicReplyResponseDto> responses = topicReplyService.getTopLevelRepliesByTopicIdOrderByUpvotes(topicId, pageable, userId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Get child replies for a specific parent reply
     */
    @GetMapping("/{parentReplyId}/children")
    public ResponseEntity<List<TopicReplyResponseDto>> getChildRepliesByParentId(
            @PathVariable Long parentReplyId) {

        log.info("Fetching child replies for parent reply: {}", parentReplyId);
        Long userId = getUserIdFromAuthentication();

        List<TopicReplyResponseDto> responses = topicReplyService.getChildRepliesByParentId(parentReplyId, userId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Get replies created by a specific user with pagination
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<TopicReplyResponseDto>> getRepliesByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        log.info("Fetching replies by user: {} with pagination - page: {}, size: {}",
                userId, page, size);

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TopicReplyResponseDto> responses = topicReplyService.getRepliesByUserId(userId, pageable);
        return ResponseEntity.ok(responses);
    }

    /**
     * Get current user's replies with pagination
     */
    @GetMapping("/my-replies")
    public ResponseEntity<Page<TopicReplyResponseDto>> getMyReplies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Long userId = getUserIdFromAuthentication();
        log.info("Fetching replies for current user: {} with pagination - page: {}, size: {}",
                userId, page, size);

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TopicReplyResponseDto> responses = topicReplyService.getRepliesByUserId(userId, pageable);
        return ResponseEntity.ok(responses);
    }

    /**
     * Update an existing topic reply
     */
    @PutMapping("/{id}")
    public ResponseEntity<TopicReplyResponseDto> updateReply(
            @PathVariable Long id,
            @Valid @RequestBody TopicReplyRequestDto requestDto) {

        log.info("Updating topic reply: {}", id);
        Long userId = getUserIdFromAuthentication();

        TopicReplyResponseDto response = topicReplyService.updateReply(id, requestDto, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a topic reply
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReply(@PathVariable Long id) {
        log.info("Deleting topic reply: {}", id);
        Long userId = getUserIdFromAuthentication();

        topicReplyService.deleteReply(id, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get reply count for a specific topic
     */
    @GetMapping("/topic/{topicId}/count")
    public ResponseEntity<Long> getReplyCountByTopicId(@PathVariable Long topicId) {
        log.info("Getting reply count for topic: {}", topicId);

        long count = topicReplyService.getReplyCountByTopicId(topicId);
        return ResponseEntity.ok(count);
    }

    /**
     * Upvote a topic reply
     */
    @PostMapping("/{id}/upvote")
    public ResponseEntity<TopicReplyResponseDto> upvoteReply(@PathVariable Long id) {
        log.info("Upvoting topic reply: {}", id);
        Long userId = getUserIdFromAuthentication();

        TopicReplyResponseDto reply = topicReplyService.handleUpvote(id, userId);
        return ResponseEntity.ok(reply);
    }

    /**
     * Downvote a topic reply
     */
    @PostMapping("/{id}/downvote")
    public ResponseEntity<TopicReplyResponseDto> downvoteReply(@PathVariable Long id) {
        log.info("Downvoting topic reply: {}", id);
        Long userId = getUserIdFromAuthentication();

        TopicReplyResponseDto reply = topicReplyService.handleDownvote(id, userId);
        return ResponseEntity.ok(reply);
    }

    /**
     * Helper method to extract user ID from authentication
     * Adjust this method based on your authentication implementation
     */
    private Long getUserIdFromAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }
}