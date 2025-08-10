package com.genoyves.ces.controller;


import com.genoyves.ces.dto.request.CreatePollRequestDto;
import com.genoyves.ces.dto.request.PollResponseRequestDto;
import com.genoyves.ces.dto.response.PollResponseDto;
import com.genoyves.ces.dto.response.PollStatsResponseDto;
import com.genoyves.ces.service.PollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/polls")
@RequiredArgsConstructor
public class PollController {

    private final PollService pollService;

    @PostMapping
    public ResponseEntity<PollResponseDto> createPoll(
            @Valid @RequestBody CreatePollRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        PollResponseDto poll = pollService.createPoll(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(poll);
    }

    @PostMapping("/respond")
    public ResponseEntity<Void> respondToPoll(
            @Valid @RequestBody PollResponseRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        pollService.respondToPoll(request, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<Page<PollResponseDto>> getAllPolls(
            Pageable pageable,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        Page<PollResponseDto> polls = pollService.getAllPolls(pageable, userId);
        return ResponseEntity.ok(polls);
    }

    @GetMapping("/my-polls")
    public ResponseEntity<Page<PollResponseDto>> getMyPolls(
            Pageable pageable,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        Page<PollResponseDto> polls = pollService.getUserCreatedPolls(userId, pageable);
        return ResponseEntity.ok(polls);
    }

    @GetMapping("/{pollId}")
    public ResponseEntity<PollResponseDto> getPollById(
            @PathVariable Long pollId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        PollResponseDto poll = pollService.getPollById(pollId, userId);
        return ResponseEntity.ok(poll);
    }

    @GetMapping("/{pollId}/stats")
    public ResponseEntity<PollStatsResponseDto> getPollStats(@PathVariable Long pollId) {
        PollStatsResponseDto stats = pollService.getPollStats(pollId);
        return ResponseEntity.ok(stats);
    }

    @PutMapping("/{pollId}")
    public ResponseEntity<PollResponseDto> updatePoll(
            @PathVariable Long pollId,
            @Valid @RequestBody CreatePollRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        PollResponseDto poll = pollService.updatePoll(pollId, request, userId);
        return ResponseEntity.ok(poll);
    }

    @PatchMapping("/{pollId}/toggle-status")
    public ResponseEntity<Void> togglePollStatus(
            @PathVariable Long pollId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        pollService.togglePollStatus(pollId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{pollId}")
    public ResponseEntity<Void> deletePoll(
            @PathVariable Long pollId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        pollService.deletePoll(pollId, userId);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(Authentication authentication) {
        // Assuming you have a way to extract user ID from authentication
        // This would depend on your security implementation
        return ((com.genoyves.ces.entity.User) authentication.getPrincipal()).getId();
    }
}