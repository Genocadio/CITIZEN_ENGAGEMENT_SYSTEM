package com.genoyves.ces.controller;

import com.genoyves.ces.dto.request.EmailRequestDto;
import com.genoyves.ces.dto.response.EmailResponseDto;
import com.genoyves.ces.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test/email")
@RequiredArgsConstructor
public class EmailTestController {

    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<EmailResponseDto> sendTestEmail(@RequestBody EmailRequestDto emailRequest) {
        EmailResponseDto response = emailService.sendEmail(emailRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-simple")
    public ResponseEntity<EmailResponseDto> sendSimpleTestEmail(
            @RequestParam String to,
            @RequestParam(defaultValue = "Test Subject") String subject,
            @RequestParam(defaultValue = "This is a test email from CES system") String body) {
        
        EmailRequestDto emailRequest = EmailRequestDto.builder()
                .to(List.of(to))
                .subject(subject)
                .body(body)
                .build();
        
        EmailResponseDto response = emailService.sendEmail(emailRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-async")
    public ResponseEntity<String> sendAsyncTestEmail(
            @RequestParam String to,
            @RequestParam(defaultValue = "Async Test Subject") String subject,
            @RequestParam(defaultValue = "This is an async test email from CES system") String body) {
        
        // This will return immediately while email is sent in background
        EmailRequestDto emailRequest = EmailRequestDto.builder()
                .to(List.of(to))
                .subject(subject)
                .body(body)
                .build();
        
        // Send email asynchronously
        emailService.sendEmail(emailRequest);
        
        return ResponseEntity.ok("Email queued for sending. Check logs for status.");
    }
}
