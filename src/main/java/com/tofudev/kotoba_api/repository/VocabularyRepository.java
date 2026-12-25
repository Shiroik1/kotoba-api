package com.tofudev.kotoba_api.repository;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.tofudev.kotoba_api.data.VocabularyData;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.SortOrder;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularySortField;
import com.tofudev.kotoba_api.model.WordCategory;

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

    public List<Vocabulary> findByFilter(
        Level level,
        WordCategory category,
        String keyword,
        VocabularySortField sortBy,
        SortOrder order
    ){
        Predicate<Vocabulary> filter = v -> true;
        Comparator<Vocabulary> comparator = buildComparator(sortBy, order);

        if(level != null){
            filter = filter.and(v -> v.level() == level);
        }

        if(category != null){
            filter = filter.and(v -> v.category() == category);
        }

        if(keyword != null && !keyword.isBlank()){
            filter = filter.and(matchesKeyword(keyword.trim()));
        }

        return vocabList.stream().filter(filter).sorted(comparator).toList();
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

    private Predicate<Vocabulary> matchesKeyword(String keyword){
        Predicate<Vocabulary> matchWord = v -> v.word().contains(keyword);
        Predicate<Vocabulary> matchMeaning = v -> v.meaning().toLowerCase(Locale.ROOT).contains(keyword);
        Predicate<Vocabulary> matchReading = v -> v.reading().contains(keyword);

        Predicate<Vocabulary> wordOrMeaningOrReading = matchWord.or(matchMeaning).or(matchReading);

        return wordOrMeaningOrReading;
    }

    private Comparator<Vocabulary> buildComparator(VocabularySortField sortBy, SortOrder order){
        Comparator<Vocabulary> comparator = switch(sortBy){
            case ID -> Comparator.comparing(Vocabulary::id);
            case READING -> Comparator.comparing(Vocabulary::reading);
            case MEANING -> Comparator.comparing(Vocabulary::meaning, String.CASE_INSENSITIVE_ORDER).thenComparing(Vocabulary::id);
        };

        if(order == SortOrder.DESC){
            comparator = comparator.reversed();
        }

        return comparator;

    }

    public Map<Level, Long> countByLevel(){
        Map<Level, Long> groupCounts = vocabList.stream().collect(Collectors.groupingBy(Vocabulary::level, Collectors.counting()));
        Map<Level, Long> counts =  new EnumMap<>(Level.class);
        for(Level level: Level.values()){
            counts.put(level, 0L);
        }

        counts.putAll(groupCounts);
        return counts;
    }

    public Map<WordCategory, Long> countByCategory(){
        Map<WordCategory, Long> groupCounts = vocabList.stream().collect(Collectors.groupingBy(Vocabulary::category, Collectors.counting()));
        Map<WordCategory, Long> counts = new EnumMap<>(WordCategory.class);
        for(WordCategory category: WordCategory.values()){
            counts.put(category, 0L);
        }

        counts.putAll(groupCounts);
        return counts;
    }

    public Map<Level, Map<WordCategory, Long>> breakdownStatistics(){
        Map<Level, Map<WordCategory, Long>> counts = vocabList.stream()
        .collect(Collectors.groupingBy(
                Vocabulary::level,
                () -> new EnumMap<>(Level.class),
                Collectors.groupingBy(
                        Vocabulary::category,
                        () -> new EnumMap<>(WordCategory.class),
                        Collectors.counting()
                )
        ));

        return counts;
    }

}
