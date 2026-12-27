package com.tofudev.kotoba_api.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.QuizType;

public record QuizResultResponse(
    UUID quizId,
    Level level,
    QuizType type,
    int totalQuestions,
    int correctAnswers,
    int incorrectAnswers,
    double percentage,
    boolean passed,
    List<QuizMistakeResponse> mistakes,
    LocalDateTime submittedAt
) {

}
