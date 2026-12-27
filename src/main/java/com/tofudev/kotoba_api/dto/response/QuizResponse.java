package com.tofudev.kotoba_api.dto.response;

import java.util.List;
import java.util.UUID;

import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.QuizType;

public record QuizResponse(
    UUID quizId,
    Level level,
    QuizType type,
    int totalQuestions,
    List<QuizQuestionResponse> questions
) {

}
