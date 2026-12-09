package com.telusko;


import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.store.embedding.*;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.Arrays;
import java.util.List;

public class App {

    interface PolicyAssistant{
        @SystemMessage("Answer strictly using the provided company policy context. If unknown, say no")
        String chat(String userMessage);
    }

    public static void main(String[] args) {

        ChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("openai/gpt-4o-mini")
                .maxTokens(500)
                .build();

         EmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
                 .baseUrl("https://openrouter.ai/api/v1")
                 .apiKey(System.getenv("OPENAI_API_KEY"))
                 .modelName("openai/text-embedding-3-small")
                 .build();

        Document companyDoc = Document.from("""
                Telusko Company Policy:
                1. Refund Policy: Customers can request a full refund within 19 days of course purchase.
                2. Leave Policy: Full-time team members receive 42 days of paid Alien Leave per year.
                3. Support Policy: WhatsApp support is strictly for enrollment queries, not doubt solving.
                """);

        EmbeddingStore<TextSegment> vectorStore = new InMemoryEmbeddingStore<>();

        EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(300, 30))
                .embeddingModel(embeddingModel)
                .embeddingStore(vectorStore)
                .build()
                .ingest(List.of(companyDoc));

        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(vectorStore)
                .embeddingModel(embeddingModel)
                .maxResults(2)
                .minScore(0.6)
                .build();


        PolicyAssistant assistant = AiServices.builder(PolicyAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(retriever)
                .build();



        String answer = assistant.chat(
                "I bought a course 2 weeks ago. Can I get my money back? Also, can I ask Java doubts on WhatsApp?");
        System.out.println("AI: " + answer);

    }

}