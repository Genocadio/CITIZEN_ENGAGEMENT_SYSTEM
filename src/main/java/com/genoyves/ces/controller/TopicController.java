package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.TopicRequestDto;
import com.genoyves.ces.dto.response.TopicResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@Slf4j
public class TopicController {

    private final TopicService topicService;

    @PostMapping
    public ResponseEntity<TopicResponseDto> createTopic(
            @Valid @RequestBody TopicRequestDto requestDto) {
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.createTopic(requestDto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicResponseDto> getTopicById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.getTopicById(id, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TopicResponseDto>> getAllTopics(Pageable pageable) {
        Long userId = getCurrentUserId();
        Page<TopicResponseDto> topics = topicService.getAllTopics(pageable, userId);
        return ResponseEntity.ok(topics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicResponseDto> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody TopicRequestDto requestDto) {
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.updateTopic(id, requestDto, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(
            @PathVariable Long id) {
        Long userId = getCurrentUserId();
        topicService.deleteTopic(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<TopicResponseDto>> getTopicsByUser(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<TopicResponseDto> topics = topicService.getTopicsByUser(userId, pageable);
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TopicResponseDto>> searchTopics(
            @RequestParam String keyword,
            Pageable pageable) {
        Long userId = getCurrentUserId();
        Page<TopicResponseDto> topics = topicService.searchTopics(keyword, pageable, userId);
        return ResponseEntity.ok(topics);
    }

    /**
     * Upvote a topic
     */
    @PostMapping("/{id}/upvote")
    public ResponseEntity<TopicResponseDto> upvoteTopic(@PathVariable Long id) {
        log.info("Upvoting topic: {}", id);
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.upvoteTopic(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Downvote a topic
     */
    @PostMapping("/{id}/downvote")
    public ResponseEntity<TopicResponseDto> downvoteTopic(@PathVariable Long id) {
        log.info("Downvoting topic: {}", id);
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.downvoteTopic(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Follow/Unfollow a topic
     */
    @PostMapping("/{id}/follow")
    public ResponseEntity<TopicResponseDto> followTopic(@PathVariable Long id) {
        log.info("Following/Unfollowing topic: {}", id);
        Long userId = getCurrentUserId();
        TopicResponseDto response = topicService.followTopic(id, userId);
        return ResponseEntity.ok(response);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }
}