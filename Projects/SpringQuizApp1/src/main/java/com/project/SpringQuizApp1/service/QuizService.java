
package com.project.SpringQuizApp1.service;

import com.project.SpringQuizApp1.model.Question;
import com.project.SpringQuizApp1.model.QuestionWrapper;
import com.project.SpringQuizApp1.model.Quiz;
import com.project.SpringQuizApp1.model.RightResponse;
import com.project.SpringQuizApp1.repository.QuestionRepo;
import com.project.SpringQuizApp1.repository.QuizRepo;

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
    private final QuestionRepo questionRepo;

    // CREATE QUIZ
    public ResponseEntity<String> createQuiz(
            String category, int numQ, String title) {

        List<Question> questionList =
                questionRepo.findRandomQuestionsByCategory(category, numQ);

        if (questionList.isEmpty()) {
            return new ResponseEntity<>(
                    "No questions found for category: " + category,
                    HttpStatus.NOT_FOUND
            );
        }

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionList(questionList);

        quizRepo.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }

    // GET QUIZ QUESTIONS
    public ResponseEntity<List<QuestionWrapper>> getQuestions(Integer id) {

        Quiz quiz = quizRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Quiz not found with ID: " + id));

        List<Question> questionsFromDb = quiz.getQuestionList();

        List<QuestionWrapper> questionsForUser = new ArrayList<>();

        for (Question question : questionsFromDb) {

            QuestionWrapper qw = new QuestionWrapper();

            qw.setId(question.getId());
            qw.setQuestionTitle(question.getQuestionTitle());
            qw.setOption1(question.getOption1());
            qw.setOption2(question.getOption2());
            qw.setOption3(question.getOption3());
            qw.setOption4(question.getOption4());

            questionsForUser.add(qw);
        }

        return new ResponseEntity<>(questionsForUser, HttpStatus.OK);
    }

    // CALCULATE QUIZ RESULT
    public ResponseEntity<Integer> calculateResult(
            Integer id, List<RightResponse> responses) {

        Quiz quiz = quizRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Quiz not found with ID: " + id));

        List<Question> questions = quiz.getQuestionList();

        int score = 0;

        for (RightResponse response : responses) {

            for (Question question : questions) {

                if (question.getId().equals(response.getId())) {

                    if (question.getRightAnswer().equalsIgnoreCase(
                            response.getResponse())) {

                        score++;
                    }

                    break;
                }
            }
        }

        return new ResponseEntity<>(score, HttpStatus.OK);
    }
}
