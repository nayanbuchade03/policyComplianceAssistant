package com.project2.policyComplianceAssistant.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AuditController {

    private final ChatClient chatClient;

    public AuditController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a strict HR Policy Compliance AI Agent. Use the provided tools to fetch real-time employee data from the database and answer the user's compliance queries accurately. Do not invent employee data.")
                .build();
    }

    @GetMapping("/audit")
    public String auditDepartment(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .functions("getEmployeesByDepartment")
                .call()
                .content();
    }
}