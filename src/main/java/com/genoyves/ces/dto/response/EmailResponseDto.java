package com.genoyves.ces.dto.response;

import com.genoyves.ces.enums.EmailStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailResponseDto {

    private EmailStatus status;
    private String message;
    private LocalDateTime sentAt;
    private List<String> successfulRecipients;
    private List<String> failedRecipients;
    private String errorDetails;
    private int totalRecipients;
    private int successfulCount;
    private int failedCount;

    public void calculateCounts() {
        this.totalRecipients = (successfulRecipients != null ? successfulRecipients.size() : 0) +
                (failedRecipients != null ? failedRecipients.size() : 0);
        this.successfulCount = successfulRecipients != null ? successfulRecipients.size() : 0;
        this.failedCount = failedRecipients != null ? failedRecipients.size() : 0;
    }
}