package com.tourpilot.service;

import com.tourpilot.client.OllamaClient;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private final OllamaClient ollamaClient;

    public AiService(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    public String chat(String message){
        return ollamaClient.chat(message);
    }


}
