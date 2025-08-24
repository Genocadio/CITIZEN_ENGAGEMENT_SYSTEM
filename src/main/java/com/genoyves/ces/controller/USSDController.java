package com.genoyves.ces.controller;

import com.genoyves.ces.service.USSDService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ussd")
@RequiredArgsConstructor
@Slf4j
public class USSDController {

    private final USSDService ussdService;

    @PostMapping(value = "/callback", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> handleUSSDCallback(
            @RequestParam(name = "sessionId", required = false) String sessionId,
            @RequestParam(name = "serviceCode", required = false) String serviceCode,
            @RequestParam(name = "phoneNumber") String phoneNumber,
            @RequestParam(name = "text", defaultValue = "") String text) {

        log.info("USSD callback received - Phone: {}, Text: '{}', SessionId: {}",
                phoneNumber, text, sessionId);

        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(response);
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("USSD Service is running");
    }

    // Test endpoint for development
    @PostMapping("/test")
    public ResponseEntity<String> testUSSD(
            @RequestParam String sessionId,
            @RequestParam String phoneNumber,
            @RequestParam(defaultValue = "") String text) {
        
        log.info("Test USSD request - Phone: {}, Text: '{}', Session: {}", phoneNumber, text, sessionId);
        
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);
        
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(response);
    }

    // Debug endpoint to get session statistics
    @GetMapping("/debug/stats")
    public ResponseEntity<Map<String, Object>> getSessionStats() {
        Map<String, Object> stats = ussdService.getSessionStats();
        return ResponseEntity.ok(stats);
    }

    // Debug endpoint to get session info
    @GetMapping("/debug/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionInfo(@PathVariable String sessionId) {
        Map<String, Object> info = ussdService.getSessionInfo(sessionId);
        return ResponseEntity.ok(info);
    }

    // Debug endpoint to reset user session
    @PostMapping("/debug/reset-session")
    public ResponseEntity<String> resetUserSession(@RequestParam String phoneNumber) {
        String result = ussdService.resetUserSession(phoneNumber);
        return ResponseEntity.ok(result);
    }

    // Debug endpoint to manually trigger session cleanup
    @PostMapping("/debug/cleanup-sessions")
    public ResponseEntity<String> cleanupSessions() {
        ussdService.cleanupOldSessions();
        return ResponseEntity.ok("Session cleanup triggered");
    }
}
