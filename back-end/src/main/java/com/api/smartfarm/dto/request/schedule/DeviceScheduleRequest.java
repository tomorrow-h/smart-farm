package com.api.smartfarm.dto.request.schedule;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.util.Set;

public record DeviceScheduleRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank String deviceId,
        @NotNull @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @NotNull @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        @NotEmpty @Size(max = 7) Set<@NotNull @Min(1) @Max(7) Integer> daysOfWeek,
        @NotNull Boolean enabled
) {}
