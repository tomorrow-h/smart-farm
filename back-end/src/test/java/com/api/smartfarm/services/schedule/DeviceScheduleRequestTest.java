package com.api.smartfarm.services.schedule;

import com.api.smartfarm.dto.request.schedule.DeviceScheduleRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class DeviceScheduleRequestTest {
    @Test void validatesRequiredFieldsAndIsoWeekdays() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validate(new DeviceScheduleRequest(" ", "d1", LocalTime.NOON, LocalTime.MIDNIGHT, Set.of(1), true)).isEmpty());
            assertFalse(validator.validate(new DeviceScheduleRequest("Water", "d1", LocalTime.NOON, LocalTime.MIDNIGHT, Set.of(), true)).isEmpty());
            assertFalse(validator.validate(new DeviceScheduleRequest("Water", "d1", LocalTime.NOON, LocalTime.MIDNIGHT, Set.of(0, 8), true)).isEmpty());
            assertFalse(validator.validate(new DeviceScheduleRequest("Water", "d1", null, LocalTime.MIDNIGHT, Set.of(1), null)).isEmpty());
            assertTrue(validator.validate(new DeviceScheduleRequest("Water", "d1", LocalTime.NOON, LocalTime.MIDNIGHT, Set.of(1, 7), true)).isEmpty());
        }
    }
}
