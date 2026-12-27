package com.tofudev.kotoba_api.repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.tofudev.kotoba_api.dto.response.QuizResultResponse;

@Repository
public class QuizResultRepository {
    private final Map<UUID, QuizResultResponse> results = new ConcurrentHashMap<>();

    public boolean saveIfAbsent(QuizResultResponse result){
        return results.putIfAbsent(result.quizId(), result) == null;
    }

    public Optional<QuizResultResponse> findByQuizId(UUID id){
        return Optional.ofNullable(results.get(id));
    }

    public boolean existsByQuizId(UUID id){
        return results.containsKey(id);
    }

    public void deleteById(UUID id){
        results.remove(id);
    }

    public int count(){
        return results.size();
    }
}
