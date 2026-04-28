package com.project2.policyComplianceAssistant.controller;

import com.project2.policyComplianceAssistant.entity.PolicyRule;
import com.project2.policyComplianceAssistant.repository.PolicyRuleRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class PolicyRuleController {

    private final PolicyRuleRepository policyRuleRepository;

    public PolicyRuleController(PolicyRuleRepository policyRuleRepository) {
        this.policyRuleRepository = policyRuleRepository;
    }

    @GetMapping
    public List<PolicyRule> getAllRules() {
        return policyRuleRepository.findAll();
    }

    @PostMapping
    public PolicyRule createRule(@RequestBody PolicyRule rule) {
        return policyRuleRepository.save(rule);
    }
}
