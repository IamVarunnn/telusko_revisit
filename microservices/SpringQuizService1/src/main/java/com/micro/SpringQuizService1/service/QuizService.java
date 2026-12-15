package com.micro.SpringQuizService1.service;


import com.micro.SpringQuizService1.feign.QuizInterface;
import com.micro.SpringQuizService1.model.QuestionWrapper;
import com.micro.SpringQuizService1.model.Quiz;
import com.micro.SpringQuizService1.model.RightResponse;

import com.micro.SpringQuizService1.repository.QuizRepo;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepo quizRepo;

    private final QuizInterface quizInterface;

    // CREATE QUIZ
    public ResponseEntity<String> createQuiz(
            String category, int numQ, String title) {


        List<Integer> questions = quizInterface.getQuestionsForQuiz(category, numQ).getBody();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizRepo.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }

    // GET QUIZ QUESTIONS
    public ResponseEntity<List<QuestionWrapper>> getQuestions(Integer id) {


        Quiz quiz = quizRepo.findById(id).get();

        List<Integer> questionIds = quiz.getQuestionIds();

        List<QuestionWrapper> questions =  quizInterface.getQuestionsFromId(questionIds).getBody();

        return new ResponseEntity<>(questions, HttpStatus.OK);
    }

    // CALCULATE QUIZ RESULT
    public ResponseEntity<Integer> calculateResult(
            Integer id, List<RightResponse> responses) {

        int score = quizInterface.getScore(responses).getBody();

        return new ResponseEntity<>(score, HttpStatus.OK);
    }
}