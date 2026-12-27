package com.tofudev.kotoba_api.model;

import java.util.List;

public record QuizQuestion(
    int questionNumber,
    Long vocabularyId,
    String question,
    List<String> choices,
    String correctAnswer
) {

}
