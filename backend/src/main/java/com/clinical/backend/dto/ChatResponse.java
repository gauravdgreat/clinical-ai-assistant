package com.clinical.backend.dto;

public record ChatResponse(ChatMessage userMessage, ChatMessage assistantMessage) {
}
