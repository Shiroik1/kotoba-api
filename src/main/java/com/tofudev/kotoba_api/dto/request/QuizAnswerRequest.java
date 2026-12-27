package com.tofudev.kotoba_api.dto.request;

public record QuizAnswerRequest(
    Integer questionNumber,
    String answer
) {

}
