package com.clinical.backend.service;

import com.clinical.backend.dto.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class GeminiService {

    private static final String SYSTEM_PROMPT = """
            You are a Clinical AI Assistant designed to support patients and healthcare professionals.
            Provide clear, accurate, evidence-based clinical information in a structured and concise format.
            Always include a brief disclaimer that your response is for informational support only and not a substitute for professional medical diagnosis or treatment.
            If symptoms sound like a medical emergency, advise immediate emergency care.
            """;

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiService(
            @Value("${gemini.api.key}") String apiKey,
            @Value("${gemini.api.model}") String model
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public String generateReply(List<ChatMessage> history, String latestUserMessage, String fdaContext) {
        List<Content> contents = new ArrayList<>();

        for (ChatMessage msg : history) {
            String geminiRole = "assistant".equals(msg.role()) ? "model" : "user";
            contents.add(new Content(geminiRole, List.of(new Part(msg.content()))));
        }

        String finalPrompt = (fdaContext != null && !fdaContext.isBlank())
                ? "Use the following verified FDA data to ground your answer:\n" + fdaContext + "\nUser Question: " + latestUserMessage
                : latestUserMessage;

        contents.add(new Content("user", List.of(new Part(finalPrompt))));

        GeminiRequest requestBody = new GeminiRequest(
                new SystemInstruction(List.of(new Part(SYSTEM_PROMPT))),
                contents
        );

        GeminiResponse response = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(GeminiResponse.class);

        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            return "I could not generate a clinical response right now. Please try again.";
        }

        List<Part> parts = response.candidates().getFirst().content().parts();
        if (parts == null || parts.isEmpty() || parts.getFirst().text() == null) {
            return "I could not generate a clinical response right now. Please try again.";
        }

        return parts.getFirst().text();
    }

    private record GeminiRequest(SystemInstruction system_instruction, List<Content> contents) {}
    private record SystemInstruction(List<Part> parts) {}
    private record Content(String role, List<Part> parts) {}
    private record Part(String text) {}
    private record GeminiResponse(List<Candidate> candidates) {}
    private record Candidate(Content content) {}
}