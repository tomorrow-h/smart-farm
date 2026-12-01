package com.api.smartfarm.dto.request.shared;

import com.api.smartfarm.enums.SortDirection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SortRequest {
    private String field;
    private SortDirection sort;
}