package com.telusko;


import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.*;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.Arrays;

public class App {

    public static void main(String[] args) {

        EmbeddingModel embeddingModel = OpenAiEmbeddingModel
                .builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("openai/text-embedding-3-small")
                .build();

        EmbeddingStore<TextSegment> vectorStore = new InMemoryEmbeddingStore<>();

        saveFact(vectorStore, embeddingModel, "At Telusko, customers can request a full refund within 19 days of course purchase");
        saveFact(vectorStore, embeddingModel, "Full-time employees receive 42 days of paid leave Alien Leave every year.");
        saveFact(vectorStore, embeddingModel, "Our Pune studio records courses using Canon EOS R6 Mark II cameras.");

        Embedding queryVector = embeddingModel.embed("How many days do i have to get my cash back?").content();

        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryVector)
                .maxResults(1)
                .minScore(0.6)
                .build();

        EmbeddingSearchResult<TextSegment> result = vectorStore.search(searchRequest);

        for(EmbeddingMatch<TextSegment> match : result.matches()){
            System.out.println("Match score : "+ match.score());
            System.out.println("Found fact : " + match.embedded().text());
        }

    }

    static void saveFact(EmbeddingStore<TextSegment> store, EmbeddingModel model, String text){
        TextSegment segment = TextSegment.from(text);
        Embedding vector = model.embed(segment).content();
        store.add(vector, segment);
    }
}