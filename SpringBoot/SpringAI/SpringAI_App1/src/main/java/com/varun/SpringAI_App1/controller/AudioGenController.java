package com.varun.SpringAI_App1.controller;

import com.openai.models.audio.AudioResponseFormat;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class AudioGenController {


    private OpenAiAudioTranscriptionModel transcriptionModel;

    private OpenAiAudioSpeechModel speechModel;

    public AudioGenController(OpenAiAudioTranscriptionModel transcriptionModel, OpenAiAudioSpeechModel speechModel){
        this.transcriptionModel = transcriptionModel;
        this.speechModel = speechModel;
    }

    @PostMapping("/api/stt")
    public String speechToText(@RequestParam("file") MultipartFile file) throws IOException {

        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
//                .language("spanish")
                .responseFormat(AudioResponseFormat.SRT)
                .build();

        AudioTranscriptionPrompt prompt =
                new AudioTranscriptionPrompt(file.getResource(), options);

        return transcriptionModel.call(prompt).getResult().getOutput();
    }

    @PostMapping("/api/tts")
    public byte[] textToSpeech(@RequestParam String text){
        OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                .speed(1.75)
                .voice(OpenAiAudioSpeechOptions.Voice.NOVA)
                .build();


        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);

        return speechModel.call(prompt).getResult().getOutput();
    }
}
