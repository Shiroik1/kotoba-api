package com.tofudev.kotoba_api.exception;

public class InvalidRequestException extends RuntimeException{
    public InvalidRequestException(String requestString){
        super("Invalid request: " + requestString);
    }
}
