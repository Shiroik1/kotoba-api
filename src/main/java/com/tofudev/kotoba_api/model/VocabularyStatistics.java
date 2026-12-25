package com.tofudev.kotoba_api.model;

import java.util.Map;

public record VocabularyStatistics(
    long total,
    Map<Level, Long> byLevel,
    Map<WordCategory, Long> byCategory
) {

}
