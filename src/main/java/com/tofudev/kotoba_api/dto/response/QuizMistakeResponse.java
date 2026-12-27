package com.tofudev.kotoba_api.dto.response;

import com.tofudev.kotoba_api.model.ExampleSentence;

public record QuizMistakeResponse(
    int questionNumber,
    String question,
    String selectedAnswer,
    String correctAnswer,
    String reading,
    String meaning,
    ExampleSentence example
) {

}
