package com.tofudev.kotoba_api.model;

public record Vocabulary(
    Long id,
    String word,
    String reading,
    String meaning,
    Level level,
    WordCategory category,
    ExampleSentence example
) {
}
