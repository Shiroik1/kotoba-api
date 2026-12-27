package com.tofudev.kotoba_api.dto.request;

public record QuizRequest(
    String level,
    Integer size,
    String type
) {

}
