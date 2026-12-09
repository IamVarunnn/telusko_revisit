package com.telusko;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;


import java.util.List;
import java.util.Scanner;


public class App {

    interface Assistance{
        String chat(String userMessage);
    }

    public static void main(String[] args) {


        ChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-6-sol")
                .maxTokens(500)
                .build();


        Assistance assistance = AiServices.builder(Assistance.class)
                .chatModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(19))
                .build();


        Scanner sc = new Scanner(System.in);
        System.out.println("Chat Started!");

        while (true){

            System.out.print("\nYou: ");
            String user = sc.nextLine();
            if("exit".equalsIgnoreCase(user)){
                break;
            }

            String reply = assistance.chat(user);
            System.out.println("AI : " + reply);
        }


    }
}