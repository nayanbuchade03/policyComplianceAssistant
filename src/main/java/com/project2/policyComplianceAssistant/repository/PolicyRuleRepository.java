package com.project2.policyComplianceAssistant.repository;

import com.project2.policyComplianceAssistant.entity.PolicyRule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRuleRepository extends JpaRepository<PolicyRule, Long> {

}
