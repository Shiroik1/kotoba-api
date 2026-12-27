package com.tofudev.kotoba_api.exception;

public class InsufficientVocabularyException extends RuntimeException{
    public InsufficientVocabularyException(){
        super("Not enough unique vocabulary to generate a quiz.");
    }
}
