package com.tofudev.kotoba_api.repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.tofudev.kotoba_api.model.Vocabulary;

@Repository
public class VocabularyRepository {

    private final List<Vocabulary> vocabList = List.of(
        new Vocabulary(1L, "学校", "がっこう", "School", "N5"),
        new Vocabulary(2L, "先生", "せんせい", "Teacher", "N5"),
        new Vocabulary(3L, "学生", "がくせい", "Student", "N5"),
        new Vocabulary(4L, "水", "みず", "Water", "N5"),
        new Vocabulary(5L, "食べる", "たべる", "Eat", "N5"),
        new Vocabulary(6L, "電車", "でんしゃ", "Train", "N5"),
        new Vocabulary(7L, "旅行", "りょこう", "Travel", "N5"),
        new Vocabulary(8L, "経験", "けいけん", "Experience", "N4"),
        new Vocabulary(9L, "準備", "じゅんび", "Preparation", "N4"),
        new Vocabulary(10L, "必要", "ひつよう", "Necessary", "N4")
    );

    public List<Vocabulary> findAll(){
        return vocabList;
    }

    public Optional<Vocabulary> findById(Long id){
        return vocabList.stream().filter(v -> v.id().equals(id)).findFirst();
    }

    public List<Vocabulary> findByLevel(String level){
        return vocabList.stream().filter(v -> v.level().equalsIgnoreCase(level)).toList();
    }

    public List<Vocabulary> search(String keyword){
        return vocabList.stream().filter(v -> v.word().contains(keyword) || v.meaning().toLowerCase(Locale.ROOT).contains(keyword) || v.reading().contains(keyword)).toList();
    }

    public long count(){
        return vocabList.size();
    }

    public long countByLevel(String level){
        return vocabList.stream().filter(v -> v.level().equalsIgnoreCase(level)).count();
    }

}
