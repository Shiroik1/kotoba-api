package com.tofudev.kotoba_api.exception;

public class VocabularyNotFoundException extends RuntimeException{

    public VocabularyNotFoundException(Long id){
        super("Vocabulary with ID " + id + " was not found.");
    }

}
