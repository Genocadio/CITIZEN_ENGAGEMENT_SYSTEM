package com.genoyves.ces.controller;

import com.genoyves.ces.service.IssueExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IssueExportController {

    private final IssueExportService issueExportService;

    @GetMapping("/csv")
    public ResponseEntity<String> exportAllIssuesToCsv() {
        try {
            String csvContent = issueExportService.exportIssuesToCsv();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", generateFileName("all_issues"));

            return new ResponseEntity<>(csvContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating CSV export: " + e.getMessage());
        }
    }

    @GetMapping("/csv/location/{locationId}")
    public ResponseEntity<String> exportIssuesByLocationToCsv(@PathVariable Long locationId) {
        try {
            String csvContent = issueExportService.exportIssuesToCsvByLocation(locationId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", generateFileName("location_" + locationId + "_issues"));

            return new ResponseEntity<>(csvContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating CSV export: " + e.getMessage());
        }
    }

    @GetMapping("/csv/date-range")
    public ResponseEntity<String> exportIssuesByDateRangeToCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        try {
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest()
                        .body("Start date cannot be after end date");
            }

            String csvContent = issueExportService.exportIssuesToCsvByDateRange(startDate, endDate);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment",
                    generateFileName("issues_" + startDate.toLocalDate() + "_to_" + endDate.toLocalDate()));

            return new ResponseEntity<>(csvContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating CSV export: " + e.getMessage());
        }
    }

    @GetMapping("/csv/download")
    public ResponseEntity<byte[]> downloadIssuesCsv(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        try {
            String csvContent;
            String fileName;

            if (locationId != null) {
                csvContent = issueExportService.exportIssuesToCsvByLocation(locationId);
                fileName = "location_" + locationId + "_issues.csv";
            } else if (startDate != null && endDate != null) {
                if (startDate.isAfter(endDate)) {
                    return ResponseEntity.badRequest().build();
                }
                csvContent = issueExportService.exportIssuesToCsvByDateRange(startDate, endDate);
                fileName = "issues_" + startDate.toLocalDate() + "_to_" + endDate.toLocalDate() + ".csv";
            } else {
                csvContent = issueExportService.exportIssuesToCsv();
                fileName = "all_issues.csv";
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/csv"));
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(csvContent.getBytes(), headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private String generateFileName(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        return prefix + "_" + timestamp + ".csv";
    }
}