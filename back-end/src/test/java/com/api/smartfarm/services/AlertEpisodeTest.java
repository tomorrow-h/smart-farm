package com.api.smartfarm.services;

import com.api.smartfarm.entities.*;
import com.api.smartfarm.enums.*;
import com.api.smartfarm.events.*;
import com.api.smartfarm.repositories.*;
import com.api.smartfarm.services.impl.AlertServiceImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.context.ApplicationEventPublisher;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlertEpisodeTest {
    private final AlertRepository alerts = mock(AlertRepository.class);
    private final ThresholdRepository thresholds = mock(ThresholdRepository.class);
    private final EntityManager em = mock(EntityManager.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final AlertServiceImpl service = new AlertServiceImpl(events, alerts, thresholds, em);
    private final Map<String, Alert> rows = new LinkedHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger();
    private Threshold threshold;
    private final LocalDateTime start = LocalDateTime.of(2026, 11, 18, 6, 0);

    @BeforeEach void setup() {
        Device device = new Device(); device.setId("d1");
        threshold = Threshold.builder().device(device).parameter(Parameter.TEMPERATURE)
                .minValue(new BigDecimal("18")).maxValue(new BigDecimal("35")).isActive(true).build();
        threshold.setId("t1");
        when(thresholds.lockForAlertEvaluation("d1", Parameter.TEMPERATURE)).thenReturn(Optional.of(threshold));
        when(alerts.findFirstByThreshold_IdAndParameterAndEpisodeManagedTrueAndEndedAtIsNull("t1", Parameter.TEMPERATURE))
                .thenAnswer(call -> rows.values().stream().filter(row -> row.isEpisodeManaged() && row.getEndedAt() == null).findFirst());
        when(alerts.save(any(Alert.class))).thenAnswer(call -> persist(call.getArgument(0)));
        when(alerts.saveAndFlush(any(Alert.class))).thenAnswer(call -> persist(call.getArgument(0)));
    }
    private Alert persist(Alert alert) {
        if (alert.getId() == null) alert.setId("a" + nextId.incrementAndGet());
        rows.put(alert.getId(), alert); return alert;
    }
    private SensorReadingCreatedEvent reading(String id, String value, int seconds) {
        return new SensorReadingCreatedEvent(id, "d1", "g1", Parameter.TEMPERATURE, new BigDecimal(value), "°C", start.plusSeconds(seconds));
    }

    @Test void oneHundredViolatingSamplesBecomeOneEpisodeWithOnlyTheLastValue() {
        for (int index = 0; index < 100; index++) service.evaluateThresholdReading(reading("r" + index, String.valueOf(40 + index), index));
        assertEquals(1, rows.size());
        Alert episode = rows.get("a1");
        assertEquals(new BigDecimal("139"), episode.getValue());
        assertEquals(100, episode.getViolationCount());
        assertEquals(start, episode.getTriggeredAt());
        assertEquals(start.plusSeconds(99), episode.getLastViolatedAt());
        assertEquals(new BigDecimal("18"), episode.getMinValue());
        assertEquals(new BigDecimal("35"), episode.getMaxValue());
        verify(events, times(1)).publishEvent(any(AlertCreatedEvent.class));
    }
    @Test void recoveryEndsEpisodeWithoutOverwritingLastBadValueAndNextBreachStartsANewEpisode() {
        Alert first = service.evaluateThresholdReading(reading("r1", "40", 0));
        service.evaluateThresholdReading(reading("r2", "42", 1));
        service.evaluateThresholdReading(reading("r3", "25", 2));
        assertEquals(new BigDecimal("42"), first.getValue());
        assertEquals(start.plusSeconds(1), first.getLastViolatedAt());
        assertEquals(start.plusSeconds(2), first.getEndedAt());
        assertEquals("NORMAL", first.getEndReason());
        assertEquals(AlertStatus.RESOLVED, first.getStatus());
        assertNull(first.getAcknowledgedAt());
        Alert next = service.evaluateThresholdReading(reading("r4", "41", 3));
        assertNotEquals(first.getId(), next.getId()); assertEquals(2, rows.size());
        verify(events, times(2)).publishEvent(any(AlertCreatedEvent.class));
    }
    @Test void movingFromAboveToBelowWithoutASafeSampleKeepsOneEpisode() {
        Alert first = service.evaluateThresholdReading(reading("r1", "40", 0));
        Alert second = service.evaluateThresholdReading(reading("r2", "10", 1));
        assertSame(first, second); assertEquals(1, rows.size());
        assertEquals(AlertType.BELOW_MIN, second.getAlertType());
        assertEquals(new BigDecimal("10"), second.getValue());
        assertEquals(new BigDecimal("18"), second.getThresholdValue());
    }
    @Test void duplicateAndOlderEventsDoNotReplaceTheLastValueOrIncreaseCount() {
        var event = reading("r1", "40", 10);
        service.evaluateThresholdReading(event); service.evaluateThresholdReading(event);
        service.evaluateThresholdReading(reading("old", "99", 5));
        assertEquals(1, rows.get("a1").getViolationCount());
        assertEquals(new BigDecimal("40"), rows.get("a1").getValue());
    }
    @Test void inclusiveBoundsAreSafeAndNormalSamplesCreateNoAlert() {
        service.evaluateThresholdReading(reading("normal1", "18", 0));
        service.evaluateThresholdReading(reading("normal2", "35", 1));
        assertTrue(rows.isEmpty()); verifyNoInteractions(events);
    }
    @Test void disablingThresholdClosesTheEpisodeAndStopsNewAlerts() {
        Alert first = service.evaluateThresholdReading(reading("r1", "40", 0));
        threshold.setActive(false);
        service.evaluateThresholdReading(reading("r2", "50", 1));
        service.evaluateThresholdReading(reading("r3", "60", 2));
        assertEquals(1, rows.size()); assertEquals("THRESHOLD_DISABLED", first.getEndReason());
        assertEquals(new BigDecimal("40"), first.getValue());
    }
    @Test void changingLimitsEndsOldEpisodeAndCapturesNewLimits() {
        Alert first = service.evaluateThresholdReading(reading("r1", "40", 0));
        threshold.setMaxValue(new BigDecimal("38"));
        Alert next = service.evaluateThresholdReading(reading("r2", "41", 1));
        assertEquals("THRESHOLD_CHANGED", first.getEndReason());
        assertEquals(new BigDecimal("35"), first.getMaxValue());
        assertEquals(new BigDecimal("38"), next.getMaxValue());
        assertEquals(2, rows.size());
    }
    @Test void acknowledgedOrManuallyResolvedEpisodesAreNotRecreatedOnEverySample() {
        Alert first = service.evaluateThresholdReading(reading("r1", "40", 0));
        first.setStatus(AlertStatus.ACKNOWLEDGED);
        service.evaluateThresholdReading(reading("r2", "41", 1));
        assertEquals(AlertStatus.ACKNOWLEDGED, first.getStatus());
        first.setStatus(AlertStatus.RESOLVED);
        service.evaluateThresholdReading(reading("r3", "42", 2));
        assertEquals(1, rows.size()); assertEquals(AlertStatus.RESOLVED, first.getStatus());
        assertEquals(new BigDecimal("42"), first.getValue());
    }
    @Test void parentIsLockedAndRefreshedBeforeSearchingForAnOpenEpisode() {
        service.evaluateThresholdReading(reading("r1", "40", 0));
        var order = inOrder(thresholds, em, alerts);
        order.verify(thresholds).lockForAlertEvaluation("d1", Parameter.TEMPERATURE);
        order.verify(em).refresh(threshold);
        order.verify(alerts).findFirstByThreshold_IdAndParameterAndEpisodeManagedTrueAndEndedAtIsNull("t1", Parameter.TEMPERATURE);
    }
}
