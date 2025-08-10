package com.genoyves.ces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationResponseDto {
    private Long id;
    private String district;
    private String sector;
    private String cell;
    private String village;
    private Double latitude;
    private Double longitude;
}