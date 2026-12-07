package com.varun.SpringAI_App1.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageGenController {

    private ChatClient chatClient;

    private OpenAiImageModel openAiImageModel;

    public ImageGenController(OpenAiImageModel openAiImageModel, ChatClient.Builder builder){
        this.openAiImageModel = openAiImageModel;
        chatClient = builder.build();
    }

    @GetMapping("/image/{query}")
    public String genImages(@PathVariable String query){

        ImagePrompt prompt = new ImagePrompt(query);
        ImageResponse response = openAiImageModel.call(prompt);

        return response.getResult().getOutput().getUrl();
    }
}
