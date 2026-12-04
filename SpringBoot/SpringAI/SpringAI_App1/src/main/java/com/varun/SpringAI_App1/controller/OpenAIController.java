package com.varun.SpringAI_App1.controller;


import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;

@RestController
public class OpenAIController {

    private ChatClient chatClient;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private VectorStore vectorStore;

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

    @PostMapping("/api/similarity")
    public double similarity(@RequestParam String text1, @RequestParam String text2){

        float[] embedding1 = embeddingModel.embed(text1);
        float[] embedding2 = embeddingModel.embed(text2);

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for(int i = 0; i < embedding1.length; i++){

            dotProduct += embedding1[i] * embedding2[i];
            norm1 += Math.pow(embedding1[i], 2);
            norm2 += Math.pow(embedding2[i], 2);
        }

        return dotProduct * 100 / (Math.sqrt(norm1) * Math.sqrt(norm2));

    }

    @PostMapping("/api/product")
    public List<Document> getProducts(@RequestParam String text){

//        return vectorStore.similaritySearch(text);

        return vectorStore.similaritySearch(SearchRequest.builder().query(text).topK(2).build());
    }

    @PostMapping("/api/ask")
    public String getAnswerRag(
            @RequestParam String query,
            @RequestParam(defaultValue = "user1") String sessionId) {

        return chatClient
                .prompt()
                .user(query)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }


}
