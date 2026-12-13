package com.project.SpringQuizApp1.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuestionController {

    @GetMapping("/question/allQuestions")
    public String getAllQuestions(){
        return "Hello You";
    }
}
