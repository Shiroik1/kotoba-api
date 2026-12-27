package com.tofudev.kotoba_api.exception;

public class QuizExpiredException extends RuntimeException{
    public QuizExpiredException(){
        super("The session has been expired.");
    }
}
