package com.genoyves.ces.dto.request;

import lombok.Data;

@Data
public class USSDRequestDto {
    private String sessionId;
    private String serviceCode;
    private String phoneNumber;
    private String text;
}
