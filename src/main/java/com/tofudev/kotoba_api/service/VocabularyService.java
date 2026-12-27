package com.tofudev.kotoba_api.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.tofudev.kotoba_api.exception.InvalidRequestException;
import com.tofudev.kotoba_api.exception.VocabularyNotFoundException;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.SortOrder;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularySortField;
import com.tofudev.kotoba_api.model.VocabularyStatistics;
import com.tofudev.kotoba_api.model.WordCategory;
import com.tofudev.kotoba_api.repository.VocabularyRepository;

@Service
public class VocabularyService {
    private final VocabularyRepository vocabularyRepository;

    public VocabularyService(VocabularyRepository vocabularyRepository){
        this.vocabularyRepository = vocabularyRepository;
    }

    public List<Vocabulary> getVocabulary(
        String level,
        String category,
        String keyword,
        String sortBy,
        String order
    ){
        Level vocabLevel = level == null ? null : parseLevel(level);
        WordCategory vocabCategory = category == null ? null : parseCategory(category);
        String searchKeyword = keyword == null ? null : normalizeKeyword(keyword);

        return vocabularyRepository.findByFilter(vocabLevel, vocabCategory, searchKeyword, parseSortField(sortBy), parseOrder(order));
    }

    public Optional<Vocabulary> getVocabularyById(Long id){
        if(id <= 0){
            throw new InvalidRequestException("ID must be greator than zero.");
        }

        Optional<Vocabulary> result = vocabularyRepository.findById(id);
        if(result.isEmpty()){
            throw new VocabularyNotFoundException(id);
        }

        return result;
    }

    public Optional<Vocabulary> getRandomVocabulary(){
        List<Vocabulary> list = vocabularyRepository.findAll();
        if(list.isEmpty()){
            throw new InvalidRequestException("No vocabularies available.");
        }

        int index = ThreadLocalRandom.current().nextInt(list.size());
        return Optional.of(list.get(index));
    }

    public List<Vocabulary> searchVocabulary(String keyword){
        if(keyword == null || keyword.isBlank()){
            throw new InvalidRequestException("Search keyword is empty.");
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
            vocabularyRepository.countByLevel(),
            vocabularyRepository.countByCategory()
        );
    }

    public Map<Level, Map<WordCategory, Long>> getBreakdown(){
        return vocabularyRepository.breakdownStatistics();
    }

    private Level parseLevel(String level){
        String normalized = normalizeKeyword(level).toUpperCase(Locale.ROOT);

        try {
            return Level.valueOf(normalized);
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException("Invalid JLPT level. Accepted values are N5, N4, N3, N2 and N1.");
        }
    }

    private WordCategory parseCategory(String category){
        String normalized = normalizeKeyword(category).toUpperCase(Locale.ROOT);

        if(normalized.contains("-")){
            normalized = normalized.replace('-', '_');
        }

        try {
            return WordCategory.valueOf(normalized);
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException(category);
        }
    }

    private VocabularySortField parseSortField(String sortBy){
        if(sortBy == null){
            return VocabularySortField.ID;
        }
        if(sortBy.isBlank()){
            throw new InvalidRequestException("Empty sorting field.");
        }

        String normalized = normalizeKeyword(sortBy).toUpperCase(Locale.ROOT);

        try {
            return VocabularySortField.valueOf(normalized);
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException("Invalid sorting field. Accepted values are id, reading and meaning.");
        }
    }

    private SortOrder parseOrder(String order){
        if(order == null){
            return SortOrder.ASC;
        }
        if(order.isBlank()){
            throw new InvalidRequestException("Empty sorting order.");
        }

        String normalized = normalizeKeyword(order).toUpperCase(Locale.ROOT);

        try{
            return SortOrder.valueOf(normalized);
        }
        catch(InvalidRequestException e){
            throw new InvalidRequestException("Invalid sorting order. Accepted values are asc and desc.");
        }
    }

    private String normalizeKeyword(String keyword){
        if(keyword == null || keyword.isBlank()){
            throw new InvalidRequestException("Empty keyword is not allowed.");
        }

        keyword = keyword.strip();

        if(keyword.length() > 50){
            throw new InvalidRequestException("Keyword must not be longer than 50.");
        }

        keyword = keyword.toLowerCase(Locale.ROOT);

        return keyword;
    }
}
