package com.api.smartfarm.dto.request.shared;

import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DateRangeRequest {
    private LocalDate startDate;
    private LocalDate endDate;

    @AssertTrue(message = "Start date must not be after end date")
    private boolean isValidDateRange() {
        if (startDate == null || endDate == null) return true;
        return !startDate.isAfter(endDate);
    }
}