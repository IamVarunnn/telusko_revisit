package com.varun.SpringAI_App1.controller;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class AudioGenController {


    private OpenAiAudioTranscriptionModel transcriptionModel;

    public AudioGenController(OpenAiAudioTranscriptionModel transcriptionModel){
        this.transcriptionModel = transcriptionModel;
    }

    @PostMapping("/api/stt")
    public String speechToText(@RequestParam("file") MultipartFile file) throws IOException {


        AudioTranscriptionPrompt prompt =
                new AudioTranscriptionPrompt(file.getResource());

        return transcriptionModel.call(prompt).getResult().getOutput();
    }
}
