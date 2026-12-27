package com.tofudev.kotoba_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tofudev.kotoba_api.dto.request.QuizRequest;
import com.tofudev.kotoba_api.dto.response.QuizResponse;
import com.tofudev.kotoba_api.service.QuizService;


@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService){
        this.quizService = quizService;
    }

    @PostMapping
    public ResponseEntity<QuizResponse> generateQuiz(@RequestBody QuizRequest request) {
        QuizResponse response = quizService.generateQuiz(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    

}
