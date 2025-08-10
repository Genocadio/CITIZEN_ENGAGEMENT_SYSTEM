package com.genoyves.ces.controller;
import com.genoyves.ces.dto.request.CreateSurveyRequestDto;
import com.genoyves.ces.dto.request.SurveySubmissionRequestDto;
import com.genoyves.ces.dto.response.SurveyResponseDto;
import com.genoyves.ces.dto.response.SurveySubmissionResponseDto;
import com.genoyves.ces.dto.response.SurveyStatsResponseDto;
import com.genoyves.ces.service.SurveyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/surveys")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;

    @PostMapping
    public ResponseEntity<SurveyResponseDto> createSurvey(
            @Valid @RequestBody CreateSurveyRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        SurveyResponseDto survey = surveyService.createSurvey(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(survey);
    }

    @PostMapping("/submit")
    public ResponseEntity<SurveySubmissionResponseDto> submitSurvey(
            @Valid @RequestBody SurveySubmissionRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        SurveySubmissionResponseDto submission = surveyService.submitSurvey(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(submission);
    }

    @PostMapping("/draft")
    public ResponseEntity<SurveySubmissionResponseDto> saveDraftSubmission(
            @Valid @RequestBody SurveySubmissionRequestDto request,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        SurveySubmissionResponseDto submission = surveyService.saveDraftSubmission(request, userId);
        return ResponseEntity.ok(submission);
    }

    @GetMapping
    public ResponseEntity<Page<SurveyResponseDto>> getAllSurveys(
            Pageable pageable,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        Page<SurveyResponseDto> surveys = surveyService.getAllSurveys(pageable, userId);
        return ResponseEntity.ok(surveys);
    }

    @GetMapping("/my-surveys")
    public ResponseEntity<Page<SurveyResponseDto>> getMySurveys(
            Pageable pageable,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        Page<SurveyResponseDto> surveys = surveyService.getUserCreatedSurveys(userId, pageable);
        return ResponseEntity.ok(surveys);
    }

    @GetMapping("/{surveyId}")
    public ResponseEntity<SurveyResponseDto> getSurveyById(
            @PathVariable Long surveyId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        SurveyResponseDto survey = surveyService.getSurveyById(surveyId, userId);
        return ResponseEntity.ok(survey);
    }

    @GetMapping("/{surveyId}/stats")
    public ResponseEntity<SurveyStatsResponseDto> getSurveyStats(@PathVariable Long surveyId) {
        SurveyStatsResponseDto stats = surveyService.getSurveyStats(surveyId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{surveyId}/submissions")
    public ResponseEntity<Page<SurveySubmissionResponseDto>> getSurveySubmissions(
            @PathVariable Long surveyId,
            Pageable pageable,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        Page<SurveySubmissionResponseDto> submissions = surveyService.getSurveySubmissions(surveyId, pageable, userId);
        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/{surveyId}/my-submission")
    public ResponseEntity<SurveySubmissionResponseDto> getMySubmission(
            @PathVariable Long surveyId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        SurveySubmissionResponseDto submission = surveyService.getUserSubmission(surveyId, userId);
        return ResponseEntity.ok(submission);
    }

    @PatchMapping("/{surveyId}/toggle-status")
    public ResponseEntity<Void> toggleSurveyStatus(
            @PathVariable Long surveyId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        surveyService.toggleSurveyStatus(surveyId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{surveyId}")
    public ResponseEntity<Void> deleteSurvey(
            @PathVariable Long surveyId,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        surveyService.deleteSurvey(surveyId, userId);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(Authentication authentication) {
        // Assuming you have a way to extract user ID from authentication
        // This would depend on your security implementation
        return ((com.genoyves.ces.entity.User) authentication.getPrincipal()).getId();
    }
}
