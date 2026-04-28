package com.project2.policyComplianceAssistant.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckPolicyRequest {

    @NotBlank
    private String text;
}
