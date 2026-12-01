package com.api.smartfarm.dto.response.garden;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GardenOptionResponse {

    private String id;
    private String name;
    private String code;
    private String description;
    private String status;
    private long deviceCount;
}