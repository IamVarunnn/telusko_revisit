package com.project.SpringAI_ProductsApp1.service;

import lombok.AllArgsConstructor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ChatBotService {

    private final ResourceLoader resourceLoader;

    private final VectorStore vectorStore;

    public String getBotResponse(String userQuery) {

        try {
            String promptStringTemplate = Files.readString(
                    resourceLoader.getResource("classpath:prompts/prompt.st")
                            .getFile()
                            .toPath()
            );

            String context = fetchSemanticContext(userQuery);
            Map<String, Object> variables = new HashMap<>();
            variables.put("userQuery", userQuery);
            variables.put("context", context);


            PromptTemplate promptTemplate = PromptTemplate.builder()
                    .template(promptStringTemplate)
                    .variables(variables)
                    .build();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "";
    }

    private String fetchSemanticContext(String userQuery) {

        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userQuery)
                        .topK(5)
                        .similarityThreshold(0.7f)
                        .build()
        );

        StringBuilder context = new StringBuilder();



        for(Document doc : docs){
            context.append(doc.getFormattedContent()).append("\n");
        }

        return context.toString();
    }
}
