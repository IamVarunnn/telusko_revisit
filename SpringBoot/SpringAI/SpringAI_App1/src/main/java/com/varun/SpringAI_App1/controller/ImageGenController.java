package com.varun.SpringAI_App1.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

        ImagePrompt prompt = new ImagePrompt(query, OpenAiImageOptions.builder()
                .quality("hd")
                .height(1024)
                .width(1024)
                .style("natural")
                .build());
        ImageResponse response = openAiImageModel.call(prompt);

        return response.getResult().getOutput().getUrl();
    }

    @PostMapping("image/{describe}")
    public String describeImage(@RequestParam String query, MultipartFile file){



        return chatClient.prompt()
                .user(u -> u.text(query)
                        .media(MimeType.valueOf(MimeTypeUtils.IMAGE_JPEG_VALUE), file.getResource()))
                .call()
                .content();

    }
}
