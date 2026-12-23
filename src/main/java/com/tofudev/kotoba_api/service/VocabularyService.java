package com.tofudev.kotoba_api.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularyStatistics;
import com.tofudev.kotoba_api.repository.VocabularyRepository;

@Service
public class VocabularyService {
    private final VocabularyRepository vocabularyRepository;

    public VocabularyService(VocabularyRepository vocabularyRepository){
        this.vocabularyRepository = vocabularyRepository;
    }

    public List<Vocabulary> getVocabulary(String level){
        if(level == null){
            return vocabularyRepository.findAll();
        }

        return vocabularyRepository.findByLevel(parseLevel(level));
    }

    public Optional<Vocabulary> getVocabularyById(Long id){
        if(id <= 0){
            throw new IllegalArgumentException("ID must be greator than zero.");
        }

        Optional<Vocabulary> result = vocabularyRepository.findById(id);
        if(result.isEmpty()){
            throw new IllegalArgumentException("Vocabulary not found.");
        }

        return result;
    }

    public Optional<Vocabulary> getRandomVocabulary(){
        List<Vocabulary> list = vocabularyRepository.findAll();
        if(list.isEmpty()){
            throw new IllegalArgumentException("No vocabularies available.");
        }

        int index = ThreadLocalRandom.current().nextInt(list.size());
        return Optional.of(list.get(index));
    }

    public List<Vocabulary> searchVocabulary(String keyword){
        if(keyword == null || keyword.isBlank()){
            throw new IllegalArgumentException("Keyword must not be empty.");
        }
        if(keyword.length() > 50){
            throw new IllegalArgumentException("Keyword must not be longer than 50 characters.");
        }

        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);

        return vocabularyRepository.search(normalizedKeyword);
    }

    public long getVocabularyCount(){
        return vocabularyRepository.count();
    }

    public VocabularyStatistics getStatistics(){
        return new VocabularyStatistics(
            vocabularyRepository.count(),
            vocabularyRepository.countByLevel(Level.N5),
            vocabularyRepository.countByLevel(Level.N4)
        );
    }

    private Level parseLevel(String level){
        if(level == null || level.isBlank()){
            throw new IllegalArgumentException("Level must not be empty.");
        }

        String normalized = level.strip().toUpperCase(Locale.ROOT);

        try {
            return Level.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JLPT level.");
        }
    }
}
