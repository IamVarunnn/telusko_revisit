package com.telusko;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;


import java.util.List;
import java.util.Scanner;


public class App {

    static class SmartTools {

        @Tool("Gets the current weather temperature for a given city")
        String getWeather(String city) {
            System.out.println(">>> [JAVA TOOL EXECUTED] Fetching live weather for: " + city);
            return "The weather in " + city + " is 28°C and sunny.";
        }

        @Tool("Calculates the exact product of two large numbers")
        long multiply(long a, long b) {
            System.out.println(">>> [JAVA TOOL EXECUTED] Multiplying " + a + " * " + b);
            return a * b;
        }
    }



    interface Agent{
        @SystemMessage("You are a helpful AI Agent. Use you available tools whenever nedded")
        String chat(String userMessage);
    }

    public static void main(String[] args) {


        ChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-6-sol")
                .maxTokens(500)
                .build();


        Agent agent = AiServices.builder(Agent.class)
                .chatModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(19))
                .tools(new SmartTools())
                .build();


        String ans = agent.chat("What is the weather in Pune right now, and what is 12 & 12");
        System.out.println("AI Agent Final Ans : " + ans);


    }
}