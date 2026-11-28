package com.clinical.backend.service;

import com.clinical.backend.dto.ChatMessage;
import com.clinical.backend.dto.ChatResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ChatService {

    private final List<ChatMessage> history = new CopyOnWriteArrayList<>();
    private final GeminiService geminiService;
    private final OpenFdaService openFdaService;

    public ChatService(GeminiService geminiService, OpenFdaService openFdaService) {
        this.geminiService = geminiService;
        this.openFdaService = openFdaService;
        history.add(new ChatMessage(
                UUID.randomUUID().toString(),
                "assistant",
                "Hello! I am your Clinical AI Assistant. How can I help you today?",
                Instant.now().toString()
        ));
    }

    public ChatResponse sendMessage(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        String trimmedContent = content.trim();

        ChatMessage userMessage = new ChatMessage(
                UUID.randomUUID().toString(),
                "user",
                trimmedContent,
                Instant.now().toString()
        );

        String fdaContext = openFdaService.fetchDrugContext(trimmedContent).orElse("");
        String aiReply = geminiService.generateReply(history, trimmedContent, fdaContext);

        ChatMessage assistantMessage = new ChatMessage(
                UUID.randomUUID().toString(),
                "assistant",
                aiReply,
                Instant.now().toString()
        );

        history.add(userMessage);
        history.add(assistantMessage);

        return new ChatResponse(userMessage, assistantMessage);
    }

    public List<ChatMessage> getHistory() {
        return List.copyOf(history);
    }

    public void clearHistory() {
        history.clear();
    }
}