package com.project2.policyComplianceAssistant.dto;

import lombok.Data;
import java.util.List;

@Data
public class AIResponse {
    private List<String> violations;
    private String explanation;
    private int riskScore;
}