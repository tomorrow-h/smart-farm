package com.api.smartfarm.observers.sensor;

import com.api.smartfarm.entities.AutomationRule;
import com.api.smartfarm.entities.Threshold;
import com.api.smartfarm.enums.PowerCommand;
import com.api.smartfarm.enums.RecoveryCondition;
import com.api.smartfarm.events.SensorReadingCreatedEvent;
import com.api.smartfarm.repositories.AutomationRuleRepository;
import com.api.smartfarm.repositories.DeviceScheduleRepository;
import com.api.smartfarm.services.DevicePowerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AutomationObserver implements SensorReadingObserver {

    private final AutomationRuleRepository automationRules;
    private final DevicePowerService devicePowerService;
    private final DeviceScheduleRepository deviceSchedules;

    @Override
    @EventListener
    public void onSensorReadingCreated(SensorReadingCreatedEvent event) {

        if (event == null || event.value() == null) {
            return;
        }

        List<AutomationRule> rules =
                automationRules
                        .findAllByThreshold_Device_IdAndThreshold_ParameterAndEnabledTrue(
                                event.deviceId(),
                                event.parameter()
                        );

        for (AutomationRule rule : rules) {
            try {
                executeRule(rule, event.value());
            } catch (Exception ex) {
                log.error(
                        "Automation failed: rule={}, sensor={}, value={}",
                        rule.getId(),
                        event.deviceId(),
                        event.value(),
                        ex
                );
            }
        }
    }

    @Transactional
    protected void executeRule(
            AutomationRule rule,
            BigDecimal value
    ) {
        if (rule == null || value == null) {
            return;
        }
        // Time scheduling owns this actuator while any enabled schedule exists.
        if (deviceSchedules.existsByDevice_IdAndEnabledTrue(rule.getActuatorDevice().getId())) return;

        Threshold threshold = rule.getThreshold();

        if (threshold == null || !threshold.isActive()) {
            return;
        }

        BigDecimal minValue = threshold.getMinValue();
        BigDecimal maxValue = threshold.getMaxValue();

        if (minValue == null || maxValue == null) {
            log.warn(
                    "Automation skipped: threshold values missing, rule={}",
                    rule.getId()
            );
            return;
        }

        if (minValue.compareTo(maxValue) >= 0) {
            log.warn(
                    "Automation skipped: minValue >= maxValue, rule={}, min={}, max={}",
                    rule.getId(),
                    minValue,
                    maxValue
            );
            return;
        }

        String lastCommand = rule.getLastCommand();

        if (lastCommand != null
                && rule.getRecoveryValue() != null
                && rule.getRecoveryCondition() != null
                && isRecoveryReached(
                value,
                rule.getRecoveryValue(),
                rule.getRecoveryCondition()
        )) {

            String belowMinCommand = commandPayload(rule.isBelowMinOn());
            String aboveMaxCommand = commandPayload(rule.isAboveMaxOn());

            if (lastCommand.equals(belowMinCommand)
                    && value.compareTo(minValue) >= 0) {

                executeRecoveryCommand(
                        rule,
                        commandPayload(!rule.isBelowMinOn()),
                        value
                );
                return;
            }

            if (lastCommand.equals(aboveMaxCommand)
                    && value.compareTo(maxValue) <= 0) {

                executeRecoveryCommand(
                        rule,
                        commandPayload(!rule.isAboveMaxOn()),
                        value
                );
                return;
            }
        }

        if (value.compareTo(minValue) < 0) {
            executeCommandIfNeeded(
                    rule,
                    rule.isBelowMinOn(),
                    value
            );
            return;
        }

        if (value.compareTo(maxValue) > 0) {
            executeCommandIfNeeded(
                    rule,
                    rule.isAboveMaxOn(),
                    value
            );
        }
    }
    private boolean isRecoveryReached(
            BigDecimal value,
            BigDecimal recoveryValue,
            RecoveryCondition recoveryCondition
    ) {

        return switch (recoveryCondition) {
            case ABOVE_OR_EQUAL ->
                    value.compareTo(recoveryValue) >= 0;

            case BELOW_OR_EQUAL ->
                    value.compareTo(recoveryValue) <= 0;
        };
    }

    private void executeCommandIfNeeded(
            AutomationRule rule,
            boolean turnOn,
            BigDecimal value
    ) {

        String command = commandPayload(turnOn);

        /*
         * Không gửi lại cùng một lệnh liên tục.
         */
        if (command.equals(rule.getLastCommand())) {
            return;
        }

        sendCommand(
                rule,
                command,
                turnOn,
                value
        );
    }

    private void executeRecoveryCommand(
            AutomationRule rule,
            String recoveryCommand,
            BigDecimal value
    ) {

        /*
         * Nếu lệnh recovery giống lệnh cuối cùng thì không gửi lại.
         */
        if (recoveryCommand.equals(rule.getLastCommand())) {
            return;
        }

        boolean turnOn =
                PowerCommand.ON.mqttPayload().equals(recoveryCommand);

        sendCommand(
                rule,
                recoveryCommand,
                turnOn,
                value
        );
    }

    private void sendCommand(
            AutomationRule rule,
            String command,
            boolean turnOn,
            BigDecimal value
    ) {

        String actuatorId = rule.getActuatorDevice().getId();

        /*
         * Điều khiển thiết bị trước.
         * Chỉ lưu lastCommand khi lời gọi điều khiển thành công.
         */
        devicePowerService.setPower(
                actuatorId,
                turnOn,
                null
        );

        rule.setLastCommand(command);

        automationRules.save(rule);

        log.info(
                "Automation executed: rule={}, actuator={}, command={}, value={}",
                rule.getId(),
                actuatorId,
                command,
                value
        );
    }

    private String commandPayload(boolean turnOn) {
        return (
                turnOn
                        ? PowerCommand.ON
                        : PowerCommand.OFF
        ).mqttPayload();
    }
}
