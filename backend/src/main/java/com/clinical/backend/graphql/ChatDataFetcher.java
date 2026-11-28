package com.clinical.backend.graphql;

import com.clinical.backend.dto.ChatMessage;
import com.clinical.backend.dto.ChatResponse;
import com.clinical.backend.service.ChatService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.List;

@DgsComponent
public class ChatDataFetcher {
    private  final ChatService chatService;
    public ChatDataFetcher(ChatService chatService) {
        this.chatService = chatService;
    }
    @DgsQuery
    public List<ChatMessage> chatHistory(){
        return chatService.getHistory();
    }
    @DgsMutation
    public ChatResponse sendMessage(@InputArgument String message){
        return chatService.sendMessage(message);
    }
    @DgsMutation
    public boolean clearHistory(){
        chatService.clearHistory();
        return true;
    }
}
