package com.tofudev.kotoba_api.repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.tofudev.kotoba_api.model.Quiz;

@Repository
public class QuizRepository {
    private final Map<UUID, Quiz> quizzes = new ConcurrentHashMap<>();

    public Quiz save(Quiz quiz){
        return quizzes.put(quiz.quizId(), quiz);
    }

    public Optional<Quiz> findById(UUID quizId){
        return Optional.ofNullable(quizzes.get(quizId));
    }

    public void deleteById(UUID quizId){
        quizzes.remove(quizId);
    }

    public int count(){
        return quizzes.size();
    }

    public void deleteCreatedAtOrBefore(LocalDateTime cutoff) {
            quizzes.values().removeIf(quiz -> !quiz.createdAt().isAfter(cutoff));
    }
}
