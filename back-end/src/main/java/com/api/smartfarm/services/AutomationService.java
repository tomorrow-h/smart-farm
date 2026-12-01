package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.automation.CreateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleRequest;
import com.api.smartfarm.dto.request.automation.UpdateAutomationRuleStatusRequest;
import com.api.smartfarm.dto.response.automation.AutomationRuleResponse;

import java.util.List;

public interface AutomationService {

    List<AutomationRuleResponse> getAutomationRules(
            String thresholdId,
            String actuatorDeviceId,
            Boolean enabled
    );

    AutomationRuleResponse getAutomationRuleById(String ruleId);

    AutomationRuleResponse createAutomationRule(
            CreateAutomationRuleRequest request
    );

    AutomationRuleResponse updateAutomationRule(
            String ruleId,
            UpdateAutomationRuleRequest request
    );

    AutomationRuleResponse updateAutomationRuleStatus(
            String ruleId,
            UpdateAutomationRuleStatusRequest request
    );

    void deleteAutomationRule(String ruleId);
}
