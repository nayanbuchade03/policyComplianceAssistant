package com.project2.policyComplianceAssistant.service;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AIClient {

    private final WebClient webClient = WebClient.create("https://api.openai.com/v1/chat/completions");

    public String analyze(String prompt) {

        String apiKey = System.getenv("OPENAI_API_KEY");

        String body = """
        {
          "model": "gpt-4o-mini",
          "messages": [
            {"role": "user", "content": "%s"}
          ],
          "temperature": 0.2
        }
        """.formatted(prompt.replace("\"", "\\\""));

        return webClient.post()
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
