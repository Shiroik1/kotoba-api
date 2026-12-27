package com.tofudev.kotoba_api.exception;

public class QuizNotSubmittedException extends RuntimeException{
    public QuizNotSubmittedException(){
        super("You haven't submit the results yet.");
    }
}
