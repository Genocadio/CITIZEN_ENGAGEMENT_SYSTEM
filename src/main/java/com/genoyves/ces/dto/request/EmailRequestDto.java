package com.genoyves.ces.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailRequestDto {

    @NotBlank(message = "Sender email is required")
    @Email(message = "Invalid sender email format")
    private String from;

    @NotEmpty(message = "At least one recipient is required")
    private List<@Email(message = "Invalid recipient email format") String> to;

    private List<@Email(message = "Invalid CC email format") String> cc;

    private List<@Email(message = "Invalid BCC email format") String> bcc;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Email body is required")
    private String body;

    @Builder.Default
    private boolean isHtml = false;

    private List<String> attachmentPaths;

    // Template-related fields (optional for template-based emails)
    private String templateName;
    private Object templateData;

    @Builder.Default
    private boolean sendIndividually = false; // If true, sends separate emails to each recipient
}