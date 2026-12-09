package com.telusko;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;


import java.util.List;


public class App {

    record Step(
            String explanation,
            String output)
    {}


    record MathSolution(
            List<Step> steps,
            String finalAnswer
    ){}

    interface MathTutor{
        @SystemMessage("You are a helpful math tutor. Guide the user throught the solution step by step")
        MathSolution solve(String equation);
    }

    public static void main(String[] args) {


        ChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-6-sol")
                .maxTokens(500)
                .build();


        MathTutor mathTutor = AiServices.builder(MathTutor.class)
                .chatModel(model)
                .build();

        MathSolution solution = mathTutor.solve("How can i solve 8x + 8 = -24?");

        for(Step step : solution.steps){
            System.out.println("Explanation: " + step.explanation);
            System.out.println("Output " + step.output);
            System.out.println();
        }
        System.out.println("Final Ans :" +solution.finalAnswer);


        System.out.println(solution.finalAnswer);


    }
}