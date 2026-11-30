package com.varun.SpringAI_App1;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class OpenAIController {

    private ChatClient chatClient;

    @Autowired
    private EmbeddingModel embeddingModel;

    // Option A: Attach SessionAdvisors directly using the auto-configured SessionService
    public OpenAIController(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();

    }

    // Option B: If you already defined a @Bean ChatClient in a @Configuration class, use this instead:
    // public OpenAIController(ChatClient chatClient) {
    //     this.chatClient = chatClient;
    // }

    @GetMapping("/api/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable String message,
                                            @RequestParam(defaultValue = "user1") String sessionId) {

        ChatResponse chatResponse = chatClient
                .prompt(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .chatResponse();

        System.out.println(chatResponse.getMetadata().getModel());

        String response = chatResponse.getResult()
                .getOutput()
                .getText();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/recommend")
    public String recommend(@RequestParam String type, @RequestParam String year, @RequestParam String lang, @RequestParam(defaultValue = "user1") String sessionId){

        String pt = """
                    I want to watch a {type} movie with good rating,
                    looking for movies around this {year},
                    the language iam looking for is {lang},
                    Suggest oen specific movie and tell me the cast and length of the movie.
                    
                    response format should be:
                    1. Movie Name
                    2. Basic Plot
                    3.Cast
                    4.Length
                    5.IMDB rating
                """;

        PromptTemplate promptTemplate = new PromptTemplate(pt);
        Prompt prompt = promptTemplate.create(Map.of("type", type, "year", year, "lang", lang));

        String response = chatClient
                .prompt(prompt)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();

        return response;

    }


    @PostMapping("/api/embedding")
    public float[] embeddings(@RequestParam String text){
        return embeddingModel.embed(text);
    }
}
