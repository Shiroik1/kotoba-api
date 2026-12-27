package com.tofudev.kotoba_api.exception;

public class QuizAlreadySubmittedException extends RuntimeException{
    public QuizAlreadySubmittedException(){
        super("This quiz has already been submitted.");
    }
}
