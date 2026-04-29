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
    private String type;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String pattern;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private String severity;

    public PolicyRule() {
    }

    public PolicyRule(String type, String category, String pattern, String description, String severity) {
        this.type = type;
        this.category = category;
        this.pattern = pattern;
        this.description = description;
        this.severity=severity;
    }
}
