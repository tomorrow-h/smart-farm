package com.api.smartfarm.integrations.adafruit;

import com.api.smartfarm.dto.request.sensor.SensorReadingRequest;
import com.api.smartfarm.entities.DeviceFeed;
import com.api.smartfarm.enums.DeviceDirection;
import com.api.smartfarm.repositories.DeviceFeedRepository;
import com.api.smartfarm.services.SensorReadingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.scheduling.annotation.Scheduled;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.UUID;

/** Subscribe to Adafruit IO groups; resolve each reported feed to a device. */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "adafruit.enabled", havingValue = "true")
public class AdafruitIoSubscriber {
    private final DeviceFeedRepository deviceFeeds;
    private final SensorReadingService readings;
    private final AdafruitDevicePresence presence;
    private final ObjectMapper mapper;

    @Value("${adafruit.username}") private String username;
    @Value("${adafruit.key}") private String key;
    private MqttClient client;
    private final Set<String> subscribedGroups = new HashSet<>();

    @PostConstruct
    public void start() throws MqttException {
        if (username.isBlank() || key.isBlank()) {
            throw new IllegalStateException("ADAFRUIT_USERNAME and ADAFRUIT_KEY are required");
        }
        client = new MqttClient("ssl://io.adafruit.com:8883",
                "smartfarm-" + UUID.randomUUID(), null);
        client.setCallback(new MqttCallbackExtended() {
            @Override public void connectComplete(boolean reconnect, String uri) {
                if (reconnect) {
                    synchronized (subscribedGroups) { subscribedGroups.clear(); }
                    refreshSubscriptions();
                }
            }
            @Override public void connectionLost(Throwable cause) {
                log.warn("Adafruit connection lost", cause);
            }
            @Override public void deliveryComplete(IMqttDeliveryToken token) { }
            @Override
            public void messageArrived(String topic, MqttMessage message) {
                String payload = new String(
                        message.getPayload(),
                        StandardCharsets.UTF_8
                );

                log.info("[Adafruit] Received topic={}, payload={}", topic, payload);

                try {
                    ingest(topic, payload);
                } catch (Exception ex) {
                    log.error("[Adafruit] Failed to ingest topic={}", topic, ex);
                }
            }
        });
        MqttConnectOptions opts = new MqttConnectOptions();
        opts.setUserName(username);
        opts.setPassword(key.toCharArray());
        opts.setAutomaticReconnect(true);
        opts.setCleanSession(true);
        client.connect(opts);
        refreshSubscriptions();
    }

    /** Reconcile subscriptions with mappings stored in PostgreSQL. */
    @Scheduled(fixedDelayString = "${adafruit.subscription-refresh-ms:5000}")
    public void refreshSubscriptions() {
        if (client == null || !client.isConnected()) return;
        Set<String> desired = deviceFeeds.findDistinctGroupKeys().stream()
                .filter(group -> group != null && !group.isBlank())
                .collect(Collectors.toSet());
        log.info("[Adafruit] Connected={}, desired groups={}",
                client.isConnected(), desired);
        synchronized (subscribedGroups) {
            for (String old : new HashSet<>(subscribedGroups)) {
                if (!desired.contains(old)) {
                    try {
                        client.unsubscribe(username + "/groups/" + old);
                        subscribedGroups.remove(old);
                        log.info("Unsubscribed from Adafruit group {}", old);
                    } catch (MqttException ex) {
                        log.warn("Failed to unsubscribe from group {}", old, ex);
                    }
                }
            }
            for (String group : desired) {
                if (subscribedGroups.contains(group)) continue;
                try {
                    client.subscribe(username + "/groups/" + group, 1);
                    subscribedGroups.add(group);
                    log.info("Subscribed to Adafruit group {}", group);
                } catch (MqttException ex) {
                    log.error("Failed to subscribe to Adafruit group {}", group, ex);
                }
            }
        }
    }

    void ingest(String topic, String json) throws Exception {
        String prefix = username + "/groups/";
        if (!topic.startsWith(prefix)) throw new IllegalArgumentException("Unexpected MQTT topic");
        String group = topic.substring(prefix.length());
        synchronized (subscribedGroups) {
            if (!subscribedGroups.contains(group))
                throw new IllegalArgumentException("Unsubscribed group");
        }
        JsonNode feeds = mapper.readTree(json).path("feeds");
        if (!feeds.isObject()) throw new IllegalArgumentException("Expected group feeds object");
        var entries = feeds.properties().iterator();
        while (entries.hasNext()) {
            var entry = entries.next();
            try {
                ingestFeed(group, entry.getKey(), entry.getValue());
            } catch (Exception ex) {
                log.warn("Rejected {} / {}: {}", group, entry.getKey(), ex.toString());
            }
        }
    }

    private void ingestFeed(String group, String feed, JsonNode rawValue) {
        // Adafruit can identify a feed by its composite key (mois.m1)
        // or by its key relative to the subscribed group (m1).
        // Use the exact key first, then the equivalent group-qualified form.
        var found = deviceFeeds.findByAdafruitGroupKeyAndAdafruitFeedKey(group, feed);
        if (found.isEmpty()) {
            String alternate = feed.startsWith(group + ".")
                    ? feed.substring(group.length() + 1)
                    : group + "." + feed;
            found = deviceFeeds.findByAdafruitGroupKeyAndAdafruitFeedKey(group, alternate);
        }
        DeviceFeed mapping = found.orElseThrow(
                () -> new IllegalArgumentException("Unmapped feed: " + group + "/" + feed));
        // A command/actuator feed must never be written to the sensor_readings table.
        if (mapping.getDirection() != DeviceDirection.INPUT) {
            return;
        }
        // Group subscriptions deliver numeric values as JSON strings.
        if (!rawValue.isTextual() && !rawValue.isNumber()) {
            throw new IllegalArgumentException("Expected numeric value");
        }
        BigDecimal value = new BigDecimal(rawValue.asText());
        if (value.precision() > 10 || value.scale() > 2) {
            throw new IllegalArgumentException("Value exceeds NUMERIC(10,2)");
        }
        readings.create(SensorReadingRequest.builder()
                .deviceId(mapping.getDevice().getId())
                .parameter(mapping.getParameter().getValue())
                .value(value)
                .build());
        // The reading was committed successfully; now update connectivity independently.
        // A presence-update failure must not undo a valid sensor measurement.
        try {
            presence.readingReceived(mapping.getDevice().getId());
        } catch (Exception ex) {
            log.warn("Unable to update Adafruit presence for device {}",
                    mapping.getDevice().getId(), ex);
        }
        log.info(
                "[Adafruit] Mapping found: group={}, feed={}, deviceId={}, direction={}, parameter={}",
                group,
                feed,
                mapping.getDevice().getId(),
                mapping.getDirection(),
                mapping.getParameter()
        );
    }

    /** Publish a command to an explicitly registered OUTPUT feed. */
    public void publishCommand(String feedKey, String payload) throws MqttException {
        if (client == null || !client.isConnected()) {
            throw new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        }
        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(1);
        client.publish(username + "/feeds/" + feedKey, message);
    }

    @PreDestroy
    public void close() {
        if (client != null) {
            try {
                if (client.isConnected()) client.disconnect();
                client.close();
            } catch (MqttException ex) {
                log.warn("Failed to close Adafruit MQTT", ex);
            }
        }
    }
}
