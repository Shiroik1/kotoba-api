package com.tofudev.kotoba_api.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record Quiz(
    UUID quizId,
    Level level,
    QuizType type,
    List<QuizQuestion> questions,
    LocalDateTime createdAt
) {

}
