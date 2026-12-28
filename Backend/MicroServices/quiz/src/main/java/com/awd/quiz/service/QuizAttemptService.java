package com.awd.quiz.service;

import com.awd.quiz.config.RabbitConfig;
import com.awd.quiz.dto.AnswerSubmissionRequest;
import com.awd.quiz.dto.PupilClientResponse;
import com.awd.quiz.dto.QuizAttemptResponse;
import com.awd.quiz.dto.QuizSubmitRequest;
import com.awd.quiz.dto.QuizSubmitResponse;
import com.awd.quiz.entity.AnswerOption;
import com.awd.quiz.entity.Question;
import com.awd.quiz.entity.Quiz;
import com.awd.quiz.entity.QuizAttempt;
import com.awd.quiz.exception.BadRequestException;
import com.awd.quiz.exception.ResourceNotFoundException;
import com.awd.quiz.mapper.QuizMapper;
import com.awd.quiz.repository.QuizAttemptRepository;
import com.awd.quiz.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class QuizAttemptService {

    private static final Logger log = LoggerFactory.getLogger(QuizAttemptService.class);

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final PupilVerificationService pupilVerificationService;
    private final RabbitTemplate rabbitTemplate;

    public QuizAttemptService(QuizRepository quizRepository,
                              QuizAttemptRepository quizAttemptRepository,
                              PupilVerificationService pupilVerificationService,
                              RabbitTemplate rabbitTemplate) {
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.pupilVerificationService = pupilVerificationService;
        this.rabbitTemplate = rabbitTemplate;
    }

    public QuizSubmitResponse submit(Long quizId, QuizSubmitRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));

        List<Question> questions = quiz.getQuestions();
        if (questions == null || questions.isEmpty()) {
            throw new BadRequestException("Quiz with id " + quizId + " has no questions");
        }

        if (request == null || request.answers() == null || request.answers().isEmpty()) {
            throw new BadRequestException("answers cannot be empty");
        }

        int score = gradeAnswers(questions, request.answers(), quizId);
        int total = questions.size();
        boolean passed = score * 2 >= total;
        int pointsAwarded = passed && quiz.getPointsAwarded() != null ? quiz.getPointsAwarded() : 0;

        PupilClientResponse pupil = pupilVerificationService.getActivePupil(request.pupilId());

        QuizAttempt attempt = new QuizAttempt(
                quiz.getId(),
                pupil.id(),
                pupil.classId(),
                score,
                total,
                passed,
                pointsAwarded,
                Instant.now()
        );
        QuizAttempt saved = quizAttemptRepository.saveAndFlush(attempt);

        if (saved.isPassed()) {
            publishQuizPassedEvent(saved);
        }

        return QuizMapper.toSubmitResponse(saved);
    }

    @Transactional(readOnly = true)
    public QuizAttemptResponse findById(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", attemptId));
        return QuizMapper.toAttemptResponse(attempt);
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> findByPupilId(Long pupilId) {
        return quizAttemptRepository.findByPupilIdOrderBySubmittedAtDesc(pupilId).stream()
                .map(QuizMapper::toAttemptResponse)
                .toList();
    }

    private int gradeAnswers(List<Question> questions, List<AnswerSubmissionRequest> answers, Long quizId) {
        Map<Long, Question> questionById = new HashMap<>();
        for (Question q : questions) {
            questionById.put(q.getId(), q);
        }

        Set<Long> seenQuestionIds = new HashSet<>();
        int score = 0;

        for (AnswerSubmissionRequest answer : answers) {
            if (answer == null || answer.questionId() == null || answer.optionId() == null) {
                throw new BadRequestException("Each answer must specify questionId and optionId");
            }
            Long questionId = answer.questionId();
            if (!seenQuestionIds.add(questionId)) {
                throw new BadRequestException("Duplicate answer for question id " + questionId);
            }
            Question question = questionById.get(questionId);
            if (question == null) {
                throw new BadRequestException("Question with id " + questionId + " does not belong to quiz " + quizId);
            }
            AnswerOption selected = question.getOptions().stream()
                    .filter(opt -> answer.optionId().equals(opt.getId()))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException(
                            "Option with id " + answer.optionId() + " does not belong to question " + questionId));
            if (selected.isCorrect()) {
                score++;
            }
        }
        return score;
    }

    private void publishQuizPassedEvent(QuizAttempt attempt) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("attemptId", attempt.getId());
        event.put("quizId", attempt.getQuizId());
        event.put("pupilId", String.valueOf(attempt.getPupilId()));
        event.put("classId", String.valueOf(attempt.getClassId()));
        event.put("points", attempt.getPointsAwarded());
        event.put("occurredAt", attempt.getSubmittedAt().toString());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.ECO_EVENTS_EXCHANGE,
                    RabbitConfig.QUIZ_PASSED_ROUTING_KEY,
                    event
            );
            log.info("Published quiz.passed event for attempt {}", attempt.getId());
        } catch (Exception ex) {
            log.error("Failed to publish quiz.passed event for attempt {}: {}", attempt.getId(), ex.getMessage(), ex);
        }
    }
}
