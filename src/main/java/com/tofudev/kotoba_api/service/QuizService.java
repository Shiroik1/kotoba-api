package com.tofudev.kotoba_api.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tofudev.kotoba_api.dto.request.QuizRequest;
import com.tofudev.kotoba_api.dto.response.QuizQuestionResponse;
import com.tofudev.kotoba_api.dto.response.QuizResponse;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Quiz;
import com.tofudev.kotoba_api.model.QuizQuestion;
import com.tofudev.kotoba_api.model.QuizType;
import com.tofudev.kotoba_api.model.SortOrder;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.VocabularySortField;
import com.tofudev.kotoba_api.repository.QuizRepository;
import com.tofudev.kotoba_api.repository.QuizResultRepository;
import com.tofudev.kotoba_api.repository.VocabularyRepository;

@Service
public class QuizService {
    private final VocabularyRepository vocabularyRepository;
    private final QuizRepository quizRepository;
    private final QuizResultRepository quizResultRepository;

    private static final int QUIZ_EXPIRE_DURATION = 30;
    private final Set<Integer> ALLOWED_SIZES = Set.of(5, 10, 15);

    public QuizService(VocabularyRepository vocabularyRepository, QuizRepository quizRepository, QuizResultRepository quizResultRepository){
        this.vocabularyRepository = vocabularyRepository;
        this.quizRepository = quizRepository;
        this.quizResultRepository = quizResultRepository;
    }

    private Level parseLevel(String level){
        String normalized = normalizeKeyword(level).toUpperCase(Locale.ROOT);

        try {
            return Level.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid JLPT level.");
        }
    }

    private QuizType parseQuizType(String type){
        String normalized = normalizeKeyword(type).toUpperCase(Locale.ROOT);

        try {
            return QuizType.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid quiz type.");
        }
    }

    private void validateQuizSize(Integer size){
        if(size == null){
            throw new IllegalArgumentException("You didn't specified the size.");
        }
        if(size <= 0){
            throw new IllegalArgumentException("Size must be greator than zero.");
        }

        if(!ALLOWED_SIZES.contains(size)){
            throw new IllegalArgumentException("Invalid siz. Only allowed sizes are 5, 10 and 15.");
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

    private List<Vocabulary> selectRandomVocabulary(List<Vocabulary> availableVocabulary, int size){
        if(size > availableVocabulary.size()){
            throw new IllegalArgumentException("Requested size exceeds the available vocabulary counts.");
        }

        List<Vocabulary> shuffledVocabulary = new ArrayList<>(availableVocabulary);

        Collections.shuffle(shuffledVocabulary);

        return List.copyOf(shuffledVocabulary.subList(0, size));
    }

    private String getQuestionText(Vocabulary vocab, QuizType type){
        return switch (type) {
            case WORD_TO_MEANING, WORD_TO_READING -> vocab.word();
            case MEANING_TO_WORD -> vocab.meaning();
        };
    }

    private String getCorrectAnswer(Vocabulary vocab, QuizType type){
        return switch(type){
            case WORD_TO_MEANING -> vocab.meaning();
            case MEANING_TO_WORD -> vocab.word();
            case WORD_TO_READING -> vocab.reading();
        };
    }

    private List<String> generateChoices(Vocabulary correctVocabulary, List<Vocabulary> candidatePool, QuizType type){
        String correctAnswer = getCorrectAnswer(correctVocabulary, type);

        List<String> sameCategory = candidatePool.stream()
                                            .filter(v -> v.category() == correctVocabulary.category())
                                            .map(v -> getCorrectAnswer(v, type))
                                            .filter(answer -> !answer.equalsIgnoreCase(correctAnswer))
                                            .distinct()
                                            .collect(Collectors.toCollection(ArrayList::new));

        Collections.shuffle(sameCategory);
        List<String> distractors = new ArrayList<>(sameCategory.subList(0, Math.min(3, sameCategory.size())));

        int remaining = 3 - distractors.size();
        if(remaining > 0){
            List<String> fallback = candidatePool.stream()
                                                 .filter(v -> v.category() != correctVocabulary.category())
                                                 .map(v -> getCorrectAnswer(v, type))
                                                 .filter(answer -> !answer.equalsIgnoreCase(correctAnswer))
                                                 .filter(answer -> !distractors.contains(answer))
                                                 .distinct()
                                                 .collect(Collectors.toCollection(ArrayList::new));

        if(fallback.size() < remaining){
            throw new IllegalArgumentException("Not enough unique choices to generate a quiz.");
        }

        Collections.shuffle(fallback);
        distractors.addAll(fallback.subList(0, remaining));
        }

        distractors.add(correctAnswer);
        Collections.shuffle(distractors);
        return List.copyOf(distractors);
    }

    public QuizResponse generateQuiz(QuizRequest request){
        Level level = parseLevel(request.level());
        QuizType type = parseQuizType(request.type());
        int size = request.size();

        validateQuizSize(size);

        List<Vocabulary> availableVocabulary = vocabularyRepository.findByFilter(level, null, null, VocabularySortField.ID, SortOrder.ASC);

        if(availableVocabulary.size() < size){
            throw new IllegalArgumentException("Not enough vocabulary available for the requested quiz size.");
        }

        List<Vocabulary> selectedVocabulary = selectRandomVocabulary(availableVocabulary, size);

        List<QuizQuestion> questions = new ArrayList<>();

        for(int i = 0; i < selectedVocabulary.size(); i++){
            Vocabulary vocabulary = selectedVocabulary.get(i);

            String question = getQuestionText(vocabulary, type);
            String correctAnswer = getCorrectAnswer(vocabulary, type);
            List<String> choices = generateChoices(vocabulary, availableVocabulary, type);

            QuizQuestion quizQuestion = new QuizQuestion(i+1, vocabulary.id(), question, choices, correctAnswer);

            questions.add(quizQuestion);
        }

        UUID quizId = UUID.randomUUID();

        Quiz quiz = new Quiz(quizId, level, type, questions, LocalDateTime.now());

        quizRepository.save(quiz);

        return toQuizResponse(quiz);
    }

    private QuizResponse toQuizResponse(Quiz quiz){
        List<QuizQuestionResponse> questions = quiz.questions().stream().map(q -> new QuizQuestionResponse(q.questionNumber(), q.question(), q.choices())).toList();
        return new QuizResponse(quiz.quizId(), quiz.level(), quiz.type(), questions.size(), questions);
    }

    private Quiz getQuizOrThrow(UUID id){
        return quizRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Resource does not exist."));
    }

    private void validateQuizSession(Quiz quiz){
        if(quizResultRepository.existsByQuizId(quiz.quizId())){
            throw new IllegalArgumentException("Quiz has already been submitted.");
        }

        LocalDateTime expiresAt = quiz.createdAt().plusMinutes(QUIZ_EXPIRE_DURATION);

        if(LocalDateTime.now().isAfter(expiresAt)){
            throw new IllegalArgumentException("Quiz expired.");
        }
    }
}
