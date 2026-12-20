package com.tourpilot.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;

@Component
public class OllamaClient {

    private final RestClient restClient =
            RestClient.create("http://localhost:11434");

    public String chat(String message) {
        //
        Map<String, String> userMessage = new HashMap<>();

        userMessage.put("role", "user");
        userMessage.put("content", message);
        //
        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(userMessage);
        //
        Map<String,Object> requestBody = new HashMap<>();

        requestBody.put("model","qwen3:4b-instruct");
        requestBody.put("messages",messages);
        requestBody.put("stream",false);
        requestBody.put("think",false);

        JsonNode response = restClient.post()
                .uri("/api/chat")
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        if (response == null){
            return "大模型未返回数据";
        }

        JsonNode messageNode = response.get("message");

        if (messageNode == null){
            return "未找到消息对象";
        }
        JsonNode contentNode = messageNode.get("content");

        if(contentNode == null){
            return "未找到回答内容";
        }

        return contentNode.asString();



    }


}
