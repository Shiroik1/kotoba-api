package com.tofudev.kotoba_api.exception;

public class QuizNotFoundException extends RuntimeException{
    public QuizNotFoundException(){
        super("Quiz not found in the repository.");
    }
}
