package com.tofudev.kotoba_api.repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.tofudev.kotoba_api.data.VocabularyData;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;

@Repository
public class VocabularyRepository {

    private final List<Vocabulary> vocabList = VocabularyData.load();

    public List<Vocabulary> findAll(){
        return vocabList;
    }

    public Optional<Vocabulary> findById(Long id){
        return vocabList.stream().filter(v -> v.id().equals(id)).findFirst();
    }

    public List<Vocabulary> findByLevel(Level level){
        return vocabList.stream().filter(v -> v.level()==level).toList();
    }

    public List<Vocabulary> search(String keyword){
        return vocabList.stream().filter(v -> v.word().contains(keyword) || v.meaning().toLowerCase(Locale.ROOT).contains(keyword) || v.reading().contains(keyword)).toList();
    }

    public long count(){
        return vocabList.size();
    }

    public long countByLevel(Level level){
        return vocabList.stream().filter(v -> v.level()==level).count();
    }

}
