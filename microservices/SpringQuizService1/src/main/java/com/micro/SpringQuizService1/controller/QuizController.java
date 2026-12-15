package com.micro.SpringQuizService1.controller;


import com.micro.SpringQuizService1.dto.QuizDto;
import com.micro.SpringQuizService1.model.QuestionWrapper;
import com.micro.SpringQuizService1.model.RightResponse;
import com.micro.SpringQuizService1.service.QuizService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("create")
    public ResponseEntity<String> createQuiz(@RequestBody QuizDto quizDto){

        return quizService.createQuiz(quizDto.getCategoryName(), quizDto.getNumQuestions(), quizDto.getTitle());
    }

    @GetMapping("get/{id}")
    public ResponseEntity<List<QuestionWrapper>> getQuiz(@PathVariable Integer id){
        return quizService.getQuestions(id);
    }

    @PostMapping("submit/{id}")
    public ResponseEntity<Integer> submitQuiz(@PathVariable Integer id, @RequestBody List<RightResponse> responses){

        return quizService.calculateResult(id, responses);
    }
}
