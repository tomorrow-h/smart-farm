package com.api.smartfarm.services.schedule;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/** End is exclusive. Overnight days belong to the day on which watering starts. */
public final class ScheduleWindow {
    private ScheduleWindow() {}
    public static boolean contains(LocalDateTime now, LocalTime start, LocalTime end, Set<Integer> days) {
        if (start.equals(end)) return false;
        LocalTime time = now.toLocalTime();
        if (start.isBefore(end)) {
            return days.contains(now.getDayOfWeek().getValue()) && !time.isBefore(start) && time.isBefore(end);
        }
        return (days.contains(now.getDayOfWeek().getValue()) && !time.isBefore(start)) ||
                (days.contains(now.minusDays(1).getDayOfWeek().getValue()) && time.isBefore(end));
    }
}
