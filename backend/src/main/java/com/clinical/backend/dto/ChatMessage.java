package com.clinical.backend.dto;

public record ChatMessage(String id, String role, String content, String timestamp) {
}