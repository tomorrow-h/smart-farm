package com.api.smartfarm.integrations.adafruit;

import com.api.smartfarm.enums.DeviceStatus;
import com.api.smartfarm.repositories.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/** Tracks device connectivity based on successfully saved Adafruit INPUT readings. */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "adafruit.enabled", havingValue = "true")
public class AdafruitDevicePresence {
    private final DeviceRepository devices;

    @Value("${adafruit.device-offline-ms:300000}")
    private long offlineAfterMs;

    /** Run only after SensorReadingService.create has committed its reading. */
    @Transactional
    public void readingReceived(String deviceId) {
        // INACTIVE is an administrator-controlled state and must not be overridden.
        devices.markAdafruitReading(deviceId, LocalDateTime.now(),
                DeviceStatus.ONLINE, DeviceStatus.INACTIVE);
    }

    @Scheduled(fixedDelayString = "${adafruit.presence-check-ms:30000}")
    @Transactional
    public void expireSilentDevices() {
        long timeout = Math.max(1000L, offlineAfterMs);
        LocalDateTime cutoff = LocalDateTime.now().minus(Duration.ofMillis(timeout));
        int changed = devices.markStaleDevicesOffline(cutoff,
                DeviceStatus.ONLINE, DeviceStatus.OFFLINE);
        if (changed > 0) {
            log.info("Marked {} silent Adafruit device(s) OFFLINE", changed);
        }
    }
}
