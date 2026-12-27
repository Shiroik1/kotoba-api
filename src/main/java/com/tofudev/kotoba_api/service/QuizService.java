package com.tofudev.kotoba_api.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.tofudev.kotoba_api.dto.request.QuizAnswerRequest;
import com.tofudev.kotoba_api.dto.request.QuizRequest;
import com.tofudev.kotoba_api.dto.request.QuizSubmissionRequest;
import com.tofudev.kotoba_api.dto.response.QuizMistakeResponse;
import com.tofudev.kotoba_api.dto.response.QuizQuestionResponse;
import com.tofudev.kotoba_api.dto.response.QuizResponse;
import com.tofudev.kotoba_api.dto.response.QuizResultResponse;
import com.tofudev.kotoba_api.exception.InsufficientVocabularyException;
import com.tofudev.kotoba_api.exception.InvalidRequestException;
import com.tofudev.kotoba_api.exception.QuizAlreadySubmittedException;
import com.tofudev.kotoba_api.exception.QuizExpiredException;
import com.tofudev.kotoba_api.exception.QuizNotFoundException;
import com.tofudev.kotoba_api.exception.QuizNotSubmittedException;
import com.tofudev.kotoba_api.exception.VocabularyNotFoundException;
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
    private static final double PASS_PERCENTAGE = 80.0;
    private final Set<Integer> ALLOWED_SIZES = Set.of(5, 10, 15);

    private final Logger log = LoggerFactory.getLogger(QuizService.class);

    public QuizService(VocabularyRepository vocabularyRepository, QuizRepository quizRepository, QuizResultRepository quizResultRepository){
        this.vocabularyRepository = vocabularyRepository;
        this.quizRepository = quizRepository;
        this.quizResultRepository = quizResultRepository;
    }

    private Level parseLevel(String level){
        String normalized = normalizeKeyword(level).toUpperCase(Locale.ROOT);

        try {
            return Level.valueOf(normalized);
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException(level);
        }
    }

    private QuizType parseQuizType(String type){
        String normalized = normalizeKeyword(type).toUpperCase(Locale.ROOT);

        try {
            return QuizType.valueOf(normalized);
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException(type);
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
            throw new IllegalArgumentException("Invalid size. Only allowed sizes are 5, 10 and 15.");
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
            throw new InsufficientVocabularyException();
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
            throw new InsufficientVocabularyException();
        }

        Collections.shuffle(fallback);
        distractors.addAll(fallback.subList(0, remaining));
        }

        distractors.add(correctAnswer);
        Collections.shuffle(distractors);
        return List.copyOf(distractors);
    }

    public QuizResponse generateQuiz(QuizRequest request){
        if(request == null){
            throw new IllegalArgumentException("Request cannot be null.");
        }

        Level level = parseLevel(request.level());
        QuizType type = parseQuizType(request.type());
        Integer size = request.size();

        validateQuizSize(size);
        log.debug("Generating quiz: level={}, type={}, size={}", level, type, size);

        List<Vocabulary> availableVocabulary = vocabularyRepository.findByFilter(level, null, null, VocabularySortField.ID, SortOrder.ASC);
        log.debug("Found {} vocabulary entries for level {}", availableVocabulary.size(), level);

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

        log.debug("Quiz generated: level={}, type={}, size={}", level, type, questions.size());

        return toQuizResponse(quiz);
    }

    private QuizResponse toQuizResponse(Quiz quiz){
        List<QuizQuestionResponse> questions = quiz.questions().stream().map(q -> new QuizQuestionResponse(q.questionNumber(), q.question(), q.choices())).toList();
        return new QuizResponse(quiz.quizId(), quiz.level(), quiz.type(), questions.size(), questions);
    }

    private Quiz getQuizOrThrow(UUID id){
        return quizRepository.findById(id).orElseThrow(() -> new QuizNotFoundException());
    }

    private void validateSubmission(Map<Integer, QuizQuestion> questionMap, QuizSubmissionRequest request){
        Set<Integer> answerdQuestions = new HashSet<>();

        if(request == null || request.answers() == null || request.answers().isEmpty()){
            throw new IllegalStateException("Answers cannot be empty.");
        }
        if(request.answers().size() != questionMap.size()){
            throw new IllegalStateException("Total number of answers must match the number of questions.");
        }
        for(QuizAnswerRequest answer: request.answers()){
            if(answer == null){
                throw new IllegalArgumentException("Answers cannot be null.");
            }
            if(answer.questionNumber() == null || answer.questionNumber() <= 0 || answer.questionNumber() > questionMap.size()){
                throw new IllegalArgumentException("Invalid question number.");
            }
            if(!answerdQuestions.add(answer.questionNumber())){
                throw new IllegalArgumentException("Duplicate questions.");
            }
            if(answer.answer() == null || answer.answer().isBlank()){
                throw new IllegalArgumentException("Empty answer.");
            }

            QuizQuestion question = questionMap.get(answer.questionNumber());

            if(!question.choices().contains(answer.answer())){
                throw new IllegalArgumentException("Invalid choice for question.");
            }
        }
    }

    private Map<Integer, QuizQuestion> buildQuestionMap(Quiz quiz){
        return quiz.questions().stream().collect(Collectors.toMap(QuizQuestion::questionNumber, Function.identity()));
    }

    private QuizResultResponse calculateResult(Quiz quiz, QuizSubmissionRequest request, Map<Integer, QuizQuestion> questionMap){
        int correctAnswers = 0;
        int totalQuestions = quiz.questions().size();
        List<QuizMistakeResponse> mistakes = new ArrayList<>();

        for(QuizAnswerRequest answer: request.answers()){
            QuizQuestion question = questionMap.get(answer.questionNumber());
            if(question.correctAnswer().equals(answer.answer())){
                correctAnswers++;
            }
            else{
                Vocabulary vocabulary = vocabularyRepository.findById(question.vocabularyId()).orElseThrow(() -> new VocabularyNotFoundException(question.vocabularyId()));
                mistakes.add(new QuizMistakeResponse(
                    answer.questionNumber(),
                    question.question(),
                    answer.answer(),
                    question.correctAnswer(),
                    vocabulary.reading(),
                    vocabulary.meaning(),
                    vocabulary.example()
                ));
            }
        }

        int incorrectAnswers = totalQuestions - correctAnswers;
        double percentage = correctAnswers * 100.0 / totalQuestions;
        double rounded = Math.round(percentage);

        return new QuizResultResponse(quiz.quizId(), quiz.level(), quiz.type(), quiz.questions().size(), correctAnswers, incorrectAnswers, rounded, rounded >= PASS_PERCENTAGE, mistakes, LocalDateTime.now());
    }

    public QuizResultResponse submitQuiz(UUID id, QuizSubmissionRequest request){
        log.debug("Processing quiz submission...");
        Quiz quiz = getQuizOrThrow(id);

        validateQuizSession(quiz);
        Map<Integer, QuizQuestion> questionMap = buildQuestionMap(quiz);
        validateSubmission(questionMap, request);
        QuizResultResponse result = calculateResult(quiz, request, questionMap);

        if (!quizResultRepository.saveIfAbsent(result)) {
            throw new QuizAlreadySubmittedException();
        }

        log.info("Quiz submitted: level={}, type={}, questions={}", quiz.level(), quiz.type(), result.totalQuestions());
        log.debug("Quiz graded: correct={}, incorrect={}, percentage={}, passed={}", result.correctAnswers(), result.incorrectAnswers(), result.percentage(), result.passed());

        return result;
    }

    public QuizResultResponse getQuizResult(UUID id){
        log.debug("Retrieving quiz result...");
        Quiz quiz = getQuizOrThrow(id);
        validateQuizExpiration(quiz);

        log.debug("Quiz result retrieved sucessfully.");

        return quizResultRepository.findByQuizId(id).orElseThrow(() -> new QuizNotSubmittedException());
    }

    public void removeExpiredQuizzes() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(QUIZ_EXPIRE_DURATION);
        log.debug("Removing expired quizzes: cutoff={}", cutoff);
        quizRepository.deleteCreatedAtOrBefore(cutoff);
    }

    private void validateQuizExpiration(Quiz quiz) {
        LocalDateTime expiresAt = quiz.createdAt().plusMinutes(QUIZ_EXPIRE_DURATION);

        if (!LocalDateTime.now().isBefore(expiresAt)) {
            throw new QuizExpiredException();
        }
    }

    private void validateQuizSession(Quiz quiz) {
        validateQuizExpiration(quiz);

        if (quizResultRepository.existsByQuizId(quiz.quizId())) {
            throw new QuizAlreadySubmittedException();
        }
    }
}
