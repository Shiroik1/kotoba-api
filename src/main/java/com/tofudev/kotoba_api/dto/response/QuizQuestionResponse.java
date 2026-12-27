package com.tofudev.kotoba_api.dto.response;

import java.util.List;

public record QuizQuestionResponse(
    int questionNumber,
    String question,
    List<String> choices
) {

}
