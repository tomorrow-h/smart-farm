package com.api.smartfarm.services.schedule;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleWindowTest {
    private boolean at(String now, String start, String end, Integer... days) {
        return ScheduleWindow.contains(LocalDateTime.parse(now), LocalTime.parse(start), LocalTime.parse(end), Set.of(days));
    }
    @Test void startInclusiveEndExclusive() {
        assertFalse(at("2026-11-16T05:59:59", "06:00", "06:15", 1));
        assertTrue(at("2026-11-16T06:00:00", "06:00", "06:15", 1));
        assertTrue(at("2026-11-16T06:14:59", "06:00", "06:15", 1));
        assertFalse(at("2026-11-16T06:15:00", "06:00", "06:15", 1));
    }
    @Test void onlySelectedDaysRun() {
        assertFalse(at("2026-11-17T06:05:00", "06:00", "06:15", 1));
    }
    @Test void overnightBelongsToStartingDayIncludingSundayRollover() {
        assertTrue(at("2026-11-15T23:00:00", "23:00", "01:00", 7));
        assertTrue(at("2026-11-16T00:59:59", "23:00", "01:00", 7));
        assertFalse(at("2026-11-16T01:00:00", "23:00", "01:00", 7));
        assertFalse(at("2026-11-16T23:30:00", "23:00", "01:00", 7));
    }
    @Test void endAtMidnightIsExclusive() {
        assertTrue(at("2026-11-16T23:59:59", "22:00", "00:00", 1));
        assertFalse(at("2026-11-17T00:00:00", "22:00", "00:00", 1));
    }
    @Test void equalTimesNeverCreateAnAllDayRun() {
        assertFalse(at("2026-11-16T06:00:00", "06:00", "06:00", 1));
    }
}
