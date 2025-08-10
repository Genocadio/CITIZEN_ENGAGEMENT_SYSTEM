package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.AnnouncementRequestDto;
import com.genoyves.ces.dto.response.AnnouncementResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import com.genoyves.ces.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @PostMapping
    public ResponseEntity<AnnouncementResponseDto> createAnnouncement(
            @Valid @RequestBody AnnouncementRequestDto requestDto,
            @AuthenticationPrincipal User currentUser) {
        AnnouncementResponseDto response = announcementService.createAnnouncement(requestDto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementResponseDto> getAnnouncementById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        AnnouncementResponseDto response = announcementService.getAnnouncementById(id, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<AnnouncementResponseDto>> getAllAnnouncements(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        Page<AnnouncementResponseDto> response = announcementService.getAllAnnouncements(pageable, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<List<AnnouncementResponseDto>> getActiveAnnouncements(
            @AuthenticationPrincipal User currentUser) {
        List<AnnouncementResponseDto> response = announcementService.getActiveAnnouncements(currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/language/{language}")
    public ResponseEntity<Page<AnnouncementResponseDto>> getAnnouncementsByLanguage(
            @PathVariable Language language,
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        Page<AnnouncementResponseDto> response = announcementService.getAnnouncementsByLanguage(language, pageable, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<AnnouncementResponseDto>> searchAnnouncements(
            @RequestParam String keyword,
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        Page<AnnouncementResponseDto> response = announcementService.searchAnnouncements(keyword, pageable, currentUser);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementResponseDto> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementRequestDto requestDto,
            @AuthenticationPrincipal User currentUser) {
        AnnouncementResponseDto response = announcementService.updateAnnouncement(id, requestDto, currentUser);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<AnnouncementResponseDto> markAsViewed(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        AnnouncementResponseDto response = announcementService.markAsViewed(id, currentUser);
        return ResponseEntity.ok(response);
    }
}