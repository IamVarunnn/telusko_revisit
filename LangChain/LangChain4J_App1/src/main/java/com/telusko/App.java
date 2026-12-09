package com.telusko;


import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;

import java.util.Arrays;

public class App {

    public static void main(String[] args) {

        EmbeddingModel embeddingModel = OpenAiEmbeddingModel
                .builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("openai/text-embedding-3-small")
                .build();

        Embedding v1 = embeddingModel.embed("What is the refund policy?").content();
        Embedding v2 = embeddingModel.embed("What is the refund policy?").content();
        Embedding v3 = embeddingModel.embed("Java garbage collection frees heap memory").content();

        System.out.println("Vector Dimensions : " + v1.dimension());
        System.out.println("First 5 floats :" + Arrays.toString(Arrays.copyOf(v1.vector(), 5)));

        double refundVsMoney = CosineSimilarity.between(v1, v2);
        double refundVsJava = CosineSimilarity.between(v1, v3);

        System.out.println("Refund vs Money Back : " + refundVsMoney * 100);
        System.out.println("Refund vs Java :" + refundVsJava * 100);
    }
}