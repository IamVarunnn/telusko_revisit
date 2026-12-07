package com.varun.SpringAI_App1.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class MovieController {

    private ChatClient chatClient;

    // Option A: Attach SessionAdvisors directly using the auto-configured SessionService
    public MovieController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);

    }

    @GetMapping("movies")
    public List<String> getMovies(@RequestParam String name){

        String message = """
                    List of top 5 movies of {name}
                    {format}
                """;

        ListOutputConverter opCon = new ListOutputConverter(new DefaultConversionService());

        PromptTemplate template = new PromptTemplate(message);

        Prompt prompt = template.create(
                Map.of("name", name, "format", opCon.getFormat())
        );
        List<String> movies = opCon.convert(chatClient.prompt(prompt).call().content());
        return movies;
    }
}
