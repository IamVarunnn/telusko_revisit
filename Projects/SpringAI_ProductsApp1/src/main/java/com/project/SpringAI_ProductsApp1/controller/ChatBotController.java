package com.project.SpringAI_ProductsApp1.controller;

import com.project.SpringAI_ProductsApp1.service.ChatBotService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
@AllArgsConstructor
public class ChatBotController {

    private final ChatBotService service;

    @GetMapping("/ask")
    public ResponseEntity<String> askBot(@RequestParam String message){

        String response = service.getBotResponse(message);

        return ResponseEntity.ok(response);
    }
}
