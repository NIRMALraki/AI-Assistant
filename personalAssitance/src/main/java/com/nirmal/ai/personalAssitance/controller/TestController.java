package com.nirmal.ai.personalAssitance.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nirmal.ai.personalAssitance.service.RAGService;


@RestController
@RequestMapping("ai")
public class TestController {

    private final ChatClient chatClient;

    @Autowired
    private RAGService ragService;

    public TestController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("test/{query}")
    public String test(@PathVariable(name="query") String query) {
        return chatClient.prompt()
        .user(query)
        .call()
        .content();        
    }

    
    
     public record StoreRequest(String text, String userId) {}

     // Endpoint to store text associated with a userId
     @PostMapping("/store")
    public ResponseEntity<Map<String, String>> store(@RequestBody StoreRequest request) {
        ragService.store(request.text(), request.userId());
        // Returning a clear JSON response is standard practice.
        return org.springframework.http.ResponseEntity.ok(Map.of("status", "success", "message", "Text stored successfully."));
    }
    // Endpoint to retrieve an answer based on a query and userId
    @GetMapping("/retrive")
    public ResponseEntity<Map<String, String>> ask(@RequestParam("userId") String userId, @RequestParam("query") String query) {
        String answer = ragService.retrive(query, userId);
        return ResponseEntity.ok(Map.of("answer", answer));
    }
 


}