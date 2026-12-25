package com.tofudev.kotoba_api.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularyStatistics;
import com.tofudev.kotoba_api.model.WordCategory;
import com.tofudev.kotoba_api.service.VocabularyService;

@RestController
@RequestMapping("/api/vocabulary")
public class VocabularyController {

    private final VocabularyService vocabularyService;

    public VocabularyController(VocabularyService vocabularyService){
        this.vocabularyService = vocabularyService;
    }

    @GetMapping
    public ResponseEntity<List<Vocabulary>> getAllVocabulary(
        @RequestParam(required=false) String level,
        @RequestParam(required=false) String category,
        @RequestParam(required=false) String keyword,
        @RequestParam(required=false) String sortBy,
        @RequestParam(required=false) String order
    ){

        return ResponseEntity.ok(vocabularyService.getVocabulary(level, category, keyword, sortBy, order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Vocabulary>> findById(@PathVariable Long id) {

        return ResponseEntity.ok(vocabularyService.getVocabularyById(id));
    }

    @GetMapping("/count")
    public long  getVocabCount() {
        return vocabularyService.getVocabularyCount();
    }

    @GetMapping("/random")
    public ResponseEntity<Optional<Vocabulary>> getRandomVocab() {

        return ResponseEntity.ok(vocabularyService.getRandomVocabulary());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Vocabulary>> searchVocab(@RequestParam(required=false) String keyword) {

        return ResponseEntity.ok(vocabularyService.searchVocabulary(keyword));

    }

    @GetMapping("/statistics")
    public ResponseEntity<VocabularyStatistics> getStatistics() {
        return ResponseEntity.ok(vocabularyService.getStatistics());
    }

    @GetMapping("/statistics/breakdown")
    public ResponseEntity<Map<Level, Map<WordCategory, Long>>> getBreakdown() {
        return ResponseEntity.ok(vocabularyService.getBreakdown());
    }
    

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidInput(IllegalArgumentException e){
        return ResponseEntity.badRequest().body(e.getMessage());
    }
    
    
    
}
