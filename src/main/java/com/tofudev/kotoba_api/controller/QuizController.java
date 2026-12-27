package com.tofudev.kotoba_api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tofudev.kotoba_api.dto.request.QuizRequest;
import com.tofudev.kotoba_api.dto.request.QuizSubmissionRequest;
import com.tofudev.kotoba_api.dto.response.QuizResponse;
import com.tofudev.kotoba_api.dto.response.QuizResultResponse;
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

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<QuizResultResponse> submitQuiz(@PathVariable UUID quizId, @RequestBody QuizSubmissionRequest request) {
        return ResponseEntity.ok(quizService.submitQuiz(quizId, request));
    }

    @GetMapping("/{quizId}/result")
    public ResponseEntity<QuizResultResponse> getResult(@PathVariable UUID quizId) {
        return ResponseEntity.ok(quizService.getQuizResult(quizId));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidInput(IllegalArgumentException e){
        return ResponseEntity.badRequest().body(e.getMessage());
    }
    
    
    

}
