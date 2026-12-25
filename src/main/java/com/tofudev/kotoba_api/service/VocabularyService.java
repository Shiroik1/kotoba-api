package com.tofudev.kotoba_api.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularyStatistics;
import com.tofudev.kotoba_api.model.WordCategory;
import com.tofudev.kotoba_api.repository.VocabularyRepository;

@Service
public class VocabularyService {
    private final VocabularyRepository vocabularyRepository;

    public VocabularyService(VocabularyRepository vocabularyRepository){
        this.vocabularyRepository = vocabularyRepository;
    }

    public List<Vocabulary> getVocabulary(String level, String category, String keyword){
        Level vocabLevel = level == null ? null : parseLevel(level);
        WordCategory vocabCategory = category == null ? null : parseCategory(category);
        String searchKeyword = keyword == null ? null : normalizeKeyword(keyword);

        return vocabularyRepository.findByFilter(vocabLevel, vocabCategory, searchKeyword);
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
            throw new IllegalArgumentException("Search keyword is empty.");
        }

        String normalized = normalizeKeyword(keyword);

        return vocabularyRepository.search(normalized);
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
        String normalized = normalizeKeyword(level).toUpperCase(Locale.ROOT);

        try {
            return Level.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JLPT level.");
        }
    }

    private WordCategory parseCategory(String category){
        String normalized = normalizeKeyword(category).toUpperCase(Locale.ROOT);

        if(normalized.contains("-")){
            normalized = normalized.replace('-', '_');
        }

        try {
            return WordCategory.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid category.");
        }
    }

    private String normalizeKeyword(String keyword){
        if(keyword == null || keyword.isBlank()){
            throw new IllegalArgumentException("Empty keyword is not allowed.");
        }

        keyword = keyword.strip();

        if(keyword.length() > 50){
            throw new IllegalArgumentException("Keyword must not be longer than 50.");
        }

        keyword = keyword.toLowerCase(Locale.ROOT);

        return keyword;
    }
}
