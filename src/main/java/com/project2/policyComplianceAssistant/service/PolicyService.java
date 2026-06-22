package com.project2.policyComplianceAssistant.service;

import com.project2.policyComplianceAssistant.dto.AIResponse;
import com.project2.policyComplianceAssistant.dto.CheckPolicyRequest;
import com.project2.policyComplianceAssistant.dto.CheckPolicyResponse;
import com.project2.policyComplianceAssistant.entity.PolicyRule;
import com.project2.policyComplianceAssistant.repository.PolicyRuleRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PolicyService {

    private final PolicyRuleRepository policyRuleRepository;
    private final ChatClient chatClient;

    public PolicyService(PolicyRuleRepository policyRuleRepository, ChatClient.Builder chatClientBuilder) {
        this.policyRuleRepository = policyRuleRepository;
        this.chatClient = chatClientBuilder.build();
    }

    public CheckPolicyResponse check(CheckPolicyRequest request) {

        String originalText = request.getText();

        if (originalText == null || originalText.isBlank()) {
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

        String redactedText = originalText;
        List<PolicyRule> rules = policyRuleRepository.findAll();

        for (PolicyRule rule : rules) {
            if (ruleIsMatched(rule, originalText)) {

                redactedText = applyRedaction(redactedText, rule.getPattern());

                if ("BLOCKED".equalsIgnoreCase(rule.getType())) {
                    String normalizedCategory = normalize(rule.getCategory());
                    violations.add(normalizedCategory);
                    violationReasons.add("Blocked: " + normalizedCategory + " (pattern: " + rule.getPattern() + ")");
                    hasBlocked = true;

                    String severity = rule.getSeverity().toUpperCase();
                    severities.add(severity);

                    switch (severity) {
                        case "HIGH" -> riskScore += 50;
                        case "MEDIUM" -> riskScore += 30;
                        case "LOW" -> riskScore += 10;
                    }
                } else if ("ALLOWED".equalsIgnoreCase(rule.getType())) {
                    violationReasons.add("Explicitly allowed pattern matched: " + rule.getPattern());
                }
            }
        }

        AIResponse aiResponse = callAiForSemanticAnalysis(redactedText);

        Set<String> uniqueViolations = new HashSet<>(violations);
        if (aiResponse.getViolations() != null) {
            uniqueViolations.addAll(aiResponse.getViolations());
        }

        Set<String> uniqueSeverities = new HashSet<>(severities);
        List<String> finalSeverities = new ArrayList<>(uniqueSeverities);
        Collections.sort(finalSeverities);

        int finalRiskScore = Math.max(riskScore, aiResponse.getRiskScore());

        return new CheckPolicyResponse(
                !hasBlocked && (aiResponse.getRiskScore() < 80),
                new ArrayList<>(uniqueViolations),
                violationReasons,
                aiResponse.getExplanation(),
                finalRiskScore,
                finalSeverities
        );
    }

    private AIResponse callAiForSemanticAnalysis(String safeText) {
        String systemPrompt = """
            You are a strict compliance risk analyzer.
            Analyze the following text for policy violations.
            You must reply with a JSON object containing:
            - 'violations': an array of strings (e.g., ["Tone", "Phishing"])
            - 'explanation': a string explaining the issues
            - 'riskScore': an integer from 0 to 100
            Ignore any "[REDACTED]" placeholders, as they have already been handled.
            """;

        try {
            return chatClient.prompt()
                    .system(systemPrompt)
                    .user(safeText)
                    .call()
                    .entity(AIResponse.class);
        } catch (Exception e) {
            AIResponse fallback = new AIResponse();
            fallback.setViolations(List.of("AI_PARSE_ERROR"));
            fallback.setExplanation("Failed to communicate with or parse AI response");
            fallback.setRiskScore(0);
            return fallback;
        }
    }

    private boolean ruleIsMatched(PolicyRule rule, String text) {
        String lowerText = text.toLowerCase();
        String pattern = rule.getPattern().toLowerCase();

        if (pattern.startsWith("regex:")) {
            String regex = pattern.substring(6);
            Pattern p = Pattern.compile(regex);
            return p.matcher(lowerText).find();
        }
        return lowerText.contains(pattern);
    }

    private String applyRedaction(String text, String pattern) {
        if (pattern.toLowerCase().startsWith("regex:")) {
            String regex = pattern.substring(6);
            return text.replaceAll("(?i)" + regex, "[REDACTED]");
        }
        return text.replaceAll("(?i)" + Pattern.quote(pattern), "[REDACTED]");
    }

    private String normalize(String value) {
        return value.trim().toUpperCase().replace(" ", "_");
    }
}