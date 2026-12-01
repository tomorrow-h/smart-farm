package com.api.smartfarm.dto.response.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceSummaryResponse {

    private String id;

    private String name;

    private String code;

    private String type;
}
