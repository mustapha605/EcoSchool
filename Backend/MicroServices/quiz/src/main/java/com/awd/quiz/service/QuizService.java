package com.awd.quiz.service;

import com.awd.quiz.config.RabbitConfig;
import com.awd.quiz.dto.QuizRequest;
import com.awd.quiz.dto.QuizResponse;
import com.awd.quiz.entity.Quiz;
import com.awd.quiz.exception.ResourceNotFoundException;
import com.awd.quiz.mapper.QuizMapper;
import com.awd.quiz.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);

    private final QuizRepository quizRepository;
    private final RabbitTemplate rabbitTemplate;

    public QuizService(QuizRepository quizRepository, RabbitTemplate rabbitTemplate) {
        this.quizRepository = quizRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> findAll() {
        return quizRepository.findAll().stream()
                .map(QuizMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizResponse findById(Long id) {
        return QuizMapper.toResponse(getQuiz(id));
    }

    public QuizResponse create(QuizRequest request) {
        Quiz quiz = QuizMapper.toEntity(request);
        Quiz saved = quizRepository.save(quiz);
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.ECO_EVENTS_EXCHANGE, "quiz.created",
                    Map.of("quizId", saved.getId()));
        } catch (Exception ex) {
            log.error("Failed to publish quiz.created event for quiz {}: {}", saved.getId(), ex.getMessage(), ex);
        }
        return QuizMapper.toResponse(saved);
    }

    public QuizResponse update(Long id, QuizRequest request) {
        Quiz quiz = getQuiz(id);
        QuizMapper.updateEntity(quiz, request);
        return QuizMapper.toResponse(quizRepository.saveAndFlush(quiz));
    }

    public void delete(Long id) {
        quizRepository.delete(getQuiz(id));
    }

    private Quiz getQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", id));
    }
}
