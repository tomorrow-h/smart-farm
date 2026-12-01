package com.api.smartfarm.repositories;

import com.api.smartfarm.entities.AutomationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutomationRuleRepository
        extends JpaRepository<AutomationRule, String> {

    List<AutomationRule>
    findAllByThreshold_Device_IdAndThreshold_ParameterAndEnabledTrue(
            String sensorDeviceId,
            com.api.smartfarm.enums.Parameter parameter
    );

    List<AutomationRule> findAllByThreshold_Id(String thresholdId);

    List<AutomationRule> findAllByEnabledTrue();
}