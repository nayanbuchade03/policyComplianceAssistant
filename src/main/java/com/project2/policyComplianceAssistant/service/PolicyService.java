package com.project2.policyComplianceAssistant.service;

import com.project2.policyComplianceAssistant.dto.CheckPolicyRequest;
import com.project2.policyComplianceAssistant.dto.CheckPolicyResponse;
import com.project2.policyComplianceAssistant.entity.PolicyRule;
import com.project2.policyComplianceAssistant.repository.PolicyRuleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PolicyService {

    private final PolicyRuleRepository policyRuleRepository;

    public PolicyService(PolicyRuleRepository policyRuleRepository) {
        this.policyRuleRepository = policyRuleRepository;
    }

    public CheckPolicyResponse check(CheckPolicyRequest request) {
        String text = request.getText();
        if (text == null || text.isBlank()) {
            return new CheckPolicyResponse(false, List.of("EMPTY_TEXT"), List.of("Text cannot be empty"));
        }

        List<String> violations = new ArrayList<>();
        List<String> violationReasons = new ArrayList<>();
        boolean hasBlocked = false;

        List<PolicyRule> rules = policyRuleRepository.findAll();

        for (PolicyRule rule : rules) {
            if (rule.getType().equals("BLOCKED")) {
                boolean matched = ruleIsMatched(rule, text);
                if (matched) {
                    violations.add(rule.getCategory());
                    violationReasons.add("Blocked category: " + rule.getCategory() + " due to pattern: " + rule.getPattern());
                    hasBlocked = true;
                }
            } else if (rule.getType().equals("ALLOWED")) {
                boolean matched = ruleIsMatched(rule, text);
                if (matched) {
                    violations.add("ALLOWED_EXPLICIT");
                    violationReasons.add("Text matches allowed rule: " + rule.getPattern() + " but other rules may block.");
                }
            }
        }

        return new CheckPolicyResponse(
                !hasBlocked,
                violations,
                violationReasons
        );
    }

    private boolean ruleIsMatched(PolicyRule rule, String text) {
        if (rule.getPattern().startsWith("regex:")) {
            String regex = rule.getPattern().substring(6);
            return text.matches(regex);
        }
        return text.contains(rule.getPattern());
    }
}
