package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.TopicRequestDto;
import com.genoyves.ces.dto.response.TopicResponseDto;
import com.genoyves.ces.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @PostMapping
    public ResponseEntity<TopicResponseDto> createTopic(
            @Valid @RequestBody TopicRequestDto requestDto,
            @RequestParam Long userId) {
        TopicResponseDto response = topicService.createTopic(requestDto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicResponseDto> getTopicById(@PathVariable Long id) {
        TopicResponseDto response = topicService.getTopicById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TopicResponseDto>> getAllTopics(Pageable pageable) {
        Page<TopicResponseDto> topics = topicService.getAllTopics(pageable);
        return ResponseEntity.ok(topics);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicResponseDto> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody TopicRequestDto requestDto,
            @RequestParam Long userId) {
        TopicResponseDto response = topicService.updateTopic(id, requestDto, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(
            @PathVariable Long id,
            @RequestParam Long userId) {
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
        Page<TopicResponseDto> topics = topicService.searchTopics(keyword, pageable);
        return ResponseEntity.ok(topics);
    }
}