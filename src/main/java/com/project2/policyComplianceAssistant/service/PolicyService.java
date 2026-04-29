package com.project2.policyComplianceAssistant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project2.policyComplianceAssistant.dto.AIResponse;
import com.project2.policyComplianceAssistant.dto.CheckPolicyRequest;
import com.project2.policyComplianceAssistant.dto.CheckPolicyResponse;
import com.project2.policyComplianceAssistant.entity.PolicyRule;
import com.project2.policyComplianceAssistant.repository.PolicyRuleRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PolicyService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PolicyRuleRepository policyRuleRepository;
    private final AIClient aiClient;

    public PolicyService(PolicyRuleRepository policyRuleRepository, AIClient aiClient) {
        this.policyRuleRepository = policyRuleRepository;
        this.aiClient = aiClient;
    }

    public CheckPolicyResponse check(CheckPolicyRequest request) {

        String text = request.getText();

        if (text == null || text.isBlank()) {
            return new CheckPolicyResponse(
                    false,
                    List.of("EMPTY_TEXT"),
                    List.of("Text cannot be empty"),
                    "No AI analysis",
                    0,
                    List.of("NONE")
            );
        }

        List<String> violations = new ArrayList<>();
        List<String> violationReasons = new ArrayList<>();
        List<String> severities = new ArrayList<>();

        boolean hasBlocked = false;
        int riskScore = 0;

        List<PolicyRule> rules = policyRuleRepository.findAll();

        for (PolicyRule rule : rules) {

            boolean matched = ruleIsMatched(rule, text);

            if ("BLOCKED".equalsIgnoreCase(rule.getType()) && matched) {

                String normalizedCategory = normalize(rule.getCategory());

                violations.add(normalizedCategory);

                violationReasons.add(
                        "Blocked: " + normalizedCategory + " (pattern: " + rule.getPattern() + ")"
                );

                hasBlocked = true;

                String severity = rule.getSeverity().toUpperCase();
                severities.add(severity);

                switch (severity) {
                    case "HIGH" -> riskScore += 50;
                    case "MEDIUM" -> riskScore += 30;
                    case "LOW" -> riskScore += 10;
                }
            }

            if ("ALLOWED".equalsIgnoreCase(rule.getType()) && matched) {
                violationReasons.add("Explicitly allowed pattern matched: " + rule.getPattern());
            }
        }

        Set<String> uniqueSeverities = new HashSet<>(severities);
        severities = new ArrayList<>(uniqueSeverities);
        Collections.sort(severities);

        String aiRaw;
        String lower = text.toLowerCase();

        if (lower.contains("password")) {
            aiRaw = """
            {
              "violations": ["Personal Data"],
              "explanation": "Text contains password",
              "riskScore": 85
            }
            """;
        } else if (lower.contains("credit card")) {
            aiRaw = """
            {
              "violations": ["Privacy"],
              "explanation": "Text contains financial information",
              "riskScore": 90
            }
            """;
        } else if (lower.matches(".*\\b(fuck|shit|damn)\\b.*")) {
            aiRaw = """
            {
              "violations": ["Language"],
              "explanation": "Text contains profanity",
              "riskScore": 60
            }
            """;
        } else {
            aiRaw = """
            {
              "violations": [],
              "explanation": "No issues detected",
              "riskScore": 10
            }
            """;
        }

        AIResponse aiResponse;

        try {
            aiResponse = objectMapper.readValue(aiRaw, AIResponse.class);
        } catch (Exception e) {
            aiResponse = new AIResponse();
            aiResponse.setViolations(List.of("AI_PARSE_ERROR"));
            aiResponse.setExplanation("Failed to parse AI response");
            aiResponse.setRiskScore(0);
        }

        Set<String> uniqueViolations = new HashSet<>(violations);
        violations = new ArrayList<>(uniqueViolations);

        int finalRiskScore = Math.max(riskScore, aiResponse.getRiskScore());

        return new CheckPolicyResponse(
                !hasBlocked,
                violations,
                violationReasons,
                aiResponse.getExplanation(),
                finalRiskScore,
                severities
        );
    }

    private boolean ruleIsMatched(PolicyRule rule, String text) {

        String lowerText = text.toLowerCase();
        String pattern = rule.getPattern().toLowerCase();

        if (pattern.startsWith("regex:")) {
            String regex = pattern.substring(6);
            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(lowerText);
            return m.find();
        }

        return lowerText.contains(pattern);
    }

    private String normalize(String value) {
        return value.trim()
                .toUpperCase()
                .replace(" ", "_");
    }
}