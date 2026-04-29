package com.project2.policyComplianceAssistant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckPolicyResponse {

    private boolean allowed;
    private List<String> violations;
    private List<String> violationReasons;

    private String aiAnalysis;
    private int riskScore;

    private List<String> severities;
}
