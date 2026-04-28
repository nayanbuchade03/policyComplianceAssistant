package com.project2.policyComplianceAssistant.controller;

import com.project2.policyComplianceAssistant.dto.CheckPolicyRequest;
import com.project2.policyComplianceAssistant.dto.CheckPolicyResponse;
import com.project2.policyComplianceAssistant.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policy")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/check")
    public CheckPolicyResponse checkPolicy(@Valid @RequestBody CheckPolicyRequest request) {
        return policyService.check(request);
    }
}
