package com.clinical.backend.controller;

import com.clinical.backend.dto.ChatMessage;
import com.clinical.backend.dto.ChatRequest;
import com.clinical.backend.dto.ChatResponse;
import com.clinical.backend.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {
    private final ChatService chatService;
    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }
    @PostMapping
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatRequest chatRequest){
        ChatResponse response= chatService.sendMessage(chatRequest.message());
        return ResponseEntity.ok(response);
    }
    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getHistory(){
        return ResponseEntity.ok(chatService.getHistory());
    }
    @DeleteMapping("/history")
    public ResponseEntity<Void> clearHistory(){
        chatService.clearHistory();
        return ResponseEntity.noContent().build();
    }
}
