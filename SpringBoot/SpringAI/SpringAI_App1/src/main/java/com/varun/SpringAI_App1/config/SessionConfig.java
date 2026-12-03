
package com.varun.SpringAI_App1.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;

@Configuration
public class SessionConfig {

    @Bean
    public SessionService sessionService() {

        return DefaultSessionService.builder()
                .sessionRepository(
                        InMemorySessionRepository.builder().build()
                )
                .build();
    }


}
