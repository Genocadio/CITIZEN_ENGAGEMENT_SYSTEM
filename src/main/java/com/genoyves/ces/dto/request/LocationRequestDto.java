package com.genoyves.ces.dto.request;

import lombok.Data;

@Data
public class LocationRequestDto {
    private String district;
    private String sector;
    private String cell;
    private String village;
    private Double latitude;
    private Double longitude;
}