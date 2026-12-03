package com.varun.SpringAI_App1.config;


import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class AppConfig {

//    @Bean
//    public VectorStore vectorStore(EmbeddingModel em) {
//        return SimpleVectorStore.builder(em).build();
//    }

    @Bean
    public VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel em) {
        return PgVectorStore.builder(jdbcTemplate, em)
                .dimensions(1536).build();
    }
}