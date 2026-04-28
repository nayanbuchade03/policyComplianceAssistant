package com.project2.policyComplianceAssistant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "policy_rules")
public class PolicyRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // e.g., "ALLOWED", "BLOCKED"

    @Column(nullable = false)
    private String category; // e.g., "LANGUAGE", "PERSONAL_DATA"

    @Column(nullable = false)
    private String pattern; // regex or keyword, e.g., "password"

    @Column(length = 500)
    private String description;

    public PolicyRule() {
    }

    public PolicyRule(String type, String category, String pattern, String description) {
        this.type = type;
        this.category = category;
        this.pattern = pattern;
        this.description = description;
    }
}
