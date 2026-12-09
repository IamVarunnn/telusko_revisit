package com.telusko;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;


import java.util.List;


public class App {

    record Event(
            String name,
            String date,
            List<String> participants
    ){}

    interface EventExtractor{
        @SystemMessage("Extract the event information")
        Event extractEvent(String userMessage);
    }

    public static void main(String[] args) {


        ChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-6-sol")
                .maxTokens(500)
                .build();


        EventExtractor assistant = AiServices.builder(EventExtractor.class)
                .chatModel(model)
                .build();

        Event event = assistant.extractEvent("Arjun has birthday on 29 Feb");
        System.out.println("Event Name : " + event.name);
        System.out.println("Event Date : " + event.date);
        System.out.println("Event Participants " + event.participants);


    }
}