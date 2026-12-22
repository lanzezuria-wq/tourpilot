package com.tourpilot.controller;

import com.tourpilot.dto.AiChatRequest;
import com.tourpilot.dto.AiChatResponse;
import com.tourpilot.service.AiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {
    private final AiService aiService;


    public AiController(AiService aiService) {
        this.aiService = aiService;
    }


    @PostMapping("/api/ai/chat")
    public AiChatResponse chat(
            @Valid @RequestBody AiChatRequest request){
        String answer = aiService.chat(request.message());
        AiChatResponse response = new AiChatResponse(answer);
        return response;
    }


}
