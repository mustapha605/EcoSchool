package com.awd.quiz.service;

import com.awd.quiz.config.RabbitConfig;
import com.awd.quiz.dto.AnswerSubmissionRequest;
import com.awd.quiz.dto.PupilClientResponse;
import com.awd.quiz.dto.QuizSubmitRequest;
import com.awd.quiz.dto.QuizSubmitResponse;
import com.awd.quiz.entity.AnswerOption;
import com.awd.quiz.entity.Question;
import com.awd.quiz.entity.Quiz;
import com.awd.quiz.entity.QuizAttempt;
import com.awd.quiz.exception.BadRequestException;
import com.awd.quiz.exception.ConflictException;
import com.awd.quiz.exception.ResourceNotFoundException;
import com.awd.quiz.exception.ServiceUnavailableException;
import com.awd.quiz.repository.QuizAttemptRepository;
import com.awd.quiz.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.net.ConnectException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @Mock
    private PupilVerificationService pupilVerificationService;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private QuizAttemptService quizAttemptService;

    private Quiz quiz;
    private PupilClientResponse activePupil;

    @BeforeEach
    void setUp() {
        quiz = new Quiz("Recycling Quiz", "Recycling", "EASY", 30);
        quiz.setId(1L);

        Question q1 = new Question("Can glass be recycled?", "Yes", quiz);
        q1.setId(10L);
        AnswerOption q1o1 = new AnswerOption("Yes", true, q1);
        q1o1.setId(101L);
        AnswerOption q1o2 = new AnswerOption("No", false, q1);
        q1o2.setId(102L);
        q1.getOptions().addAll(List.of(q1o1, q1o2));

        Question q2 = new Question("Can batteries go in normal trash?", "No", quiz);
        q2.setId(20L);
        AnswerOption q2o1 = new AnswerOption("Yes", false, q2);
        q2o1.setId(201L);
        AnswerOption q2o2 = new AnswerOption("No", true, q2);
        q2o2.setId(202L);
        q2.getOptions().addAll(List.of(q2o1, q2o2));

        quiz.getQuestions().addAll(List.of(q1, q2));
        activePupil = new PupilClientResponse(12L, "Lina", "Benali", "lina@eco.school", 3L, true);
    }

    @Test
    @SuppressWarnings("unchecked")
    void submit_whenPassed_savesAttemptAndPublishesQuizPassedEvent() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(12L)).thenReturn(activePupil);
        when(quizAttemptRepository.saveAndFlush(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt attempt = inv.getArgument(0);
            attempt.setId(99L);
            return attempt;
        });

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L),
                new AnswerSubmissionRequest(20L, 202L)
        ));

        QuizSubmitResponse response = quizAttemptService.submit(1L, request);

        assertThat(response.attemptId()).isEqualTo(99L);
        assertThat(response.quizId()).isEqualTo(1L);
        assertThat(response.pupilId()).isEqualTo(12L);
        assertThat(response.classId()).isEqualTo(3L);
        assertThat(response.score()).isEqualTo(2);
        assertThat(response.total()).isEqualTo(2);
        assertThat(response.passed()).isTrue();
        assertThat(response.pointsAwarded()).isEqualTo(30);

        ArgumentCaptor<Map<String, Object>> eventCaptor = ArgumentCaptor.forClass(Map.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.ECO_EVENTS_EXCHANGE),
                eq(RabbitConfig.QUIZ_PASSED_ROUTING_KEY),
                eventCaptor.capture()
        );
        Map<String, Object> event = eventCaptor.getValue();
        assertThat(event.get("attemptId")).isEqualTo(99L);
        assertThat(event.get("quizId")).isEqualTo(1L);
        assertThat(event.get("pupilId")).isEqualTo("12");
        assertThat(event.get("classId")).isEqualTo("3");
        assertThat(event.get("points")).isEqualTo(30);
        assertThat(event.get("occurredAt")).isInstanceOf(String.class).asString().isNotBlank();
    }

    @Test
    void submit_whenFailed_savesAttemptWithoutPublishingEvent() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(12L)).thenReturn(activePupil);
        when(quizAttemptRepository.saveAndFlush(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt attempt = inv.getArgument(0);
            attempt.setId(55L);
            return attempt;
        });

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 102L),
                new AnswerSubmissionRequest(20L, 201L)
        ));

        QuizSubmitResponse response = quizAttemptService.submit(1L, request);

        assertThat(response.score()).isZero();
        assertThat(response.total()).isEqualTo(2);
        assertThat(response.passed()).isFalse();
        assertThat(response.pointsAwarded()).isZero();
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void submit_whenRabbitMqDown_doesNotFailResponse() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(12L)).thenReturn(activePupil);
        when(quizAttemptRepository.saveAndFlush(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt attempt = inv.getArgument(0);
            attempt.setId(77L);
            return attempt;
        });
        doThrow(new AmqpConnectException(new ConnectException("RabbitMQ down")))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L),
                new AnswerSubmissionRequest(20L, 202L)
        ));

        QuizSubmitResponse response = quizAttemptService.submit(1L, request);

        assertThat(response.attemptId()).isEqualTo(77L);
        assertThat(response.passed()).isTrue();
        assertThat(response.pointsAwarded()).isEqualTo(30);
    }

    @Test
    void submit_whenPupilUnknown_throwsNotFoundAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(999L))
                .thenThrow(new ResourceNotFoundException("Pupil", 999L));

        QuizSubmitRequest request = new QuizSubmitRequest(999L, List.of(
                new AnswerSubmissionRequest(10L, 101L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenPupilInactive_throwsConflictAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(12L))
                .thenThrow(new ConflictException("Pupil with id 12 is inactive"));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(ConflictException.class);
        verifyNoInteractions(quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenSchoolClassUnavailable_throwsServiceUnavailableAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(pupilVerificationService.getActivePupil(12L))
                .thenThrow(new ServiceUnavailableException("down", new RuntimeException()));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(ServiceUnavailableException.class);
        verifyNoInteractions(quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenOptionDoesNotBelongToQuestion_throwsBadRequestAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 201L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("201");
        verifyNoInteractions(pupilVerificationService, quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenDuplicateQuestion_throwsBadRequestAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L),
                new AnswerSubmissionRequest(10L, 102L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Duplicate");
        verifyNoInteractions(pupilVerificationService, quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenUnknownQuestion_throwsBadRequestAndSavesNothing() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(999L, 101L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("999");
        verifyNoInteractions(pupilVerificationService, quizAttemptRepository, rabbitTemplate);
    }

    @Test
    void submit_whenQuizHasNoQuestions_throwsBadRequestAndSavesNothing() {
        Quiz emptyQuiz = new Quiz("Empty", "Topic", "EASY", 10);
        emptyQuiz.setId(2L);
        when(quizRepository.findById(2L)).thenReturn(Optional.of(emptyQuiz));

        QuizSubmitRequest request = new QuizSubmitRequest(12L, List.of(
                new AnswerSubmissionRequest(10L, 101L)
        ));

        assertThatThrownBy(() -> quizAttemptService.submit(2L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("no questions");
        verifyNoInteractions(pupilVerificationService, quizAttemptRepository, rabbitTemplate);
    }
}
