package com.tofudev.kotoba_api.data;

import java.util.List;

import com.tofudev.kotoba_api.model.ExampleSentence;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.WordCategory;

public class VocabularyData {

    private VocabularyData(){
    }

    public static List<Vocabulary> load(){
        return List.of(
            new Vocabulary(1L, "学校", "がっこう", "School", Level.N5, WordCategory.NOUN, new ExampleSentence("毎日学校へ行きます。", "I go to school everyday.")),
        new Vocabulary(2L, "先生", "せんせい", "Teacher", Level.N5, WordCategory.NOUN, new ExampleSentence("ミラさんは先生です。", "Miller is a teacher.")),
        new Vocabulary(3L, "学生", "がくせい", "Student", Level.N5, WordCategory.NOUN, new ExampleSentence("カリナさんは学生ですか。","Is Karina a student?")),
        new Vocabulary(4L, "水", "みず", "Water", Level.N5, WordCategory.NOUN, new ExampleSentence("水を飲みたいです。","I want to drink water.")),
        new Vocabulary(5L, "食べる", "たべる", "Eat", Level.N5, WordCategory.VERB, new ExampleSentence("毎日昼ごはんを何時に食べますか。", "What time do you eat lunch everyday?")),
        new Vocabulary(6L, "電車", "でんしゃ", "Train", Level.N5, WordCategory.NOUN, new ExampleSentence("電車で仕事へ行きます。", "I go to work by train.")),
        new Vocabulary(7L, "旅行", "りょこう", "Travel", Level.N5, WordCategory.NOUN, new ExampleSentence("旅行が好きですか。", "Do you like to travel?")),
        new Vocabulary(8L, "経験", "けいけん", "Experience", Level.N4, WordCategory.NOUN, new ExampleSentence("仕事の経験がありますか。", "Do you have work experience?")),
        new Vocabulary(9L, "準備", "じゅんび", "Preparation", Level.N4, WordCategory.NOUN, new ExampleSentence("準備がある？", "Are you ready?")),
        new Vocabulary(10L, "必要", "ひつよう", "Necessary", Level.N4, WordCategory.NA_ADJECTIVE, new ExampleSentence("経験の必要があります。", "You need experience."))
        );
    }

}
