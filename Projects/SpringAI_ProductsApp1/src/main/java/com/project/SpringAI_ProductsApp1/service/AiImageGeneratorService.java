package com.project.SpringAI_ProductsApp1.service;

import lombok.AllArgsConstructor;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URL;

@Service
@AllArgsConstructor
public class AiImageGeneratorService {

    private final ImageModel imageModel;

    public byte[] generateImage(String prompt) {

        OpenAiImageOptions options = OpenAiImageOptions.builder()
                .width(1024)
                .height(1024)
                .quality("standard")
                .responseFormat("url")
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(prompt, options);

        ImageResponse response = imageModel
                .call(imagePrompt);

        String imageUrl = response.getResult().getOutput().getUrl();

        try {
            return new URL(imageUrl).openStream().readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
