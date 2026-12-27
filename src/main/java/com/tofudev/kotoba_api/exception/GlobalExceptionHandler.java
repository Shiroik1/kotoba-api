package com.tofudev.kotoba_api.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.tofudev.kotoba_api.dto.response.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiErrorResponse> buildError(
        HttpStatus status,
        String message,
        HttpServletRequest request
    ){
        log.debug("Request rejected: method={}, path={}, status={}", request.getMethod(), request.getRequestURI(), status.value());

        ApiErrorResponse response = new ApiErrorResponse(
            LocalDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI()
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest(InvalidRequestException e, HttpServletRequest request){
        return buildError(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    @ExceptionHandler({
        VocabularyNotFoundException.class,
        QuizNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponse> handleNotFound(RuntimeException e, HttpServletRequest request){
        return buildError(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler({
        QuizAlreadySubmittedException.class,
        QuizNotSubmittedException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflict(RuntimeException e, HttpServletRequest request){
        return buildError(HttpStatus.CONFLICT, e.getMessage(), request);
    }

    @ExceptionHandler(QuizExpiredException.class)
    public ResponseEntity<ApiErrorResponse> handleExpired(QuizExpiredException e, HttpServletRequest request){
        return buildError(HttpStatus.GONE, e.getMessage(), request);
    }

    @ExceptionHandler(InsufficientVocabularyException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficientVocabulary(InsufficientVocabularyException e, HttpServletRequest request){
        return buildError(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request){
        String message = "Invalid value for parameter " + e.getName() + ".";
        return buildError(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleMalformEntity(HttpMessageNotReadableException e, HttpServletRequest request){
        String message = "Invalid request body. Check the JSON structure and field types.";
        return buildError(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(MissingServletRequestParameterException e, HttpServletRequest request){
        String message = "Missing required parameters.";
        return buildError(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedMethod(HttpRequestMethodNotSupportedException e, HttpServletRequest request){
        String message = "Unsupported HTTP method.";
        return buildError(HttpStatus.METHOD_NOT_ALLOWED, message, request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedMedia(HttpMediaTypeNotSupportedException e, HttpServletRequest request){
        String message = "Unsupported content type";
        return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE, message, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleFallbackExceptions(Exception e, HttpServletRequest request){
        String message = "Internal Server Error!";
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, message, request);
    }
}
