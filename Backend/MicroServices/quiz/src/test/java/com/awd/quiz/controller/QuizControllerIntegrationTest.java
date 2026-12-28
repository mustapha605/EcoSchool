package com.awd.quiz.controller;

import com.awd.quiz.client.SchoolClassClient;
import com.awd.quiz.config.RabbitConfig;
import com.awd.quiz.dto.PupilClientResponse;
import com.awd.quiz.repository.QuizAttemptRepository;
import com.awd.quiz.repository.QuizRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:quiz_test_db;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class QuizControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockBean
    private SchoolClassClient schoolClassClient;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    private Long quizId;
    private Long q1Id;
    private Long q1CorrectOptionId;
    private Long q1WrongOptionId;
    private Long q2Id;
    private Long q2CorrectOptionId;

    @BeforeEach
    void setUp() throws Exception {
        quizAttemptRepository.deleteAll();
        quizRepository.deleteAll();
        circuitBreakerRegistry.circuitBreaker("schoolClassService").reset();
        reset(schoolClassClient, rabbitTemplate);

        String createQuizBody = """
                {
                  "title": "Water Saving Quiz",
                  "topic": "Water",
                  "difficulty": "EASY",
                  "pointsAwarded": 25,
                  "active": true,
                  "questions": [
                    {
                      "text": "Should you turn off the tap while brushing?",
                      "explanation": "Saves liters of water.",
                      "options": [
                        { "text": "Yes", "correct": true },
                        { "text": "No", "correct": false }
                      ]
                    },
                    {
                      "text": "Is rainwater useful for gardens?",
                      "explanation": "Rainwater reduces tap water usage.",
                      "options": [
                        { "text": "Yes", "correct": true },
                        { "text": "No", "correct": false }
                      ]
                    }
                  ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/quizzes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createQuizBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        quizId = root.get("id").asLong();
        JsonNode q1 = root.get("questions").get(0);
        q1Id = q1.get("id").asLong();
        q1CorrectOptionId = q1.get("options").get(0).get("id").asLong();
        q1WrongOptionId = q1.get("options").get(1).get("id").asLong();
        JsonNode q2 = root.get("questions").get(1);
        q2Id = q2.get("id").asLong();
        q2CorrectOptionId = q2.get("options").get(0).get("id").asLong();
        reset(rabbitTemplate);
    }

    @Test
    void fullSubmitAndAttemptsFlow_whenPassed() throws Exception {
        when(schoolClassClient.getPupil(12L))
                .thenReturn(new PupilClientResponse(12L, "Maya", "K.", "maya@eco.school", 5L, true));

        String submitBody = """
                {
                  "pupilId": 12,
                  "answers": [
                    { "questionId": %d, "optionId": %d },
                    { "questionId": %d, "optionId": %d }
                  ]
                }
                """.formatted(q1Id, q1CorrectOptionId, q2Id, q2CorrectOptionId);

        MvcResult submitResult = mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quizId").value(quizId))
                .andExpect(jsonPath("$.pupilId").value(12))
                .andExpect(jsonPath("$.classId").value(5))
                .andExpect(jsonPath("$.score").value(2))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.pointsAwarded").value(25))
                .andReturn();

        Long attemptId = objectMapper.readTree(submitResult.getResponse().getContentAsString())
                .get("attemptId").asLong();

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.ECO_EVENTS_EXCHANGE),
                eq(RabbitConfig.QUIZ_PASSED_ROUTING_KEY),
                any(Map.class)
        );

        mockMvc.perform(get("/api/attempts/{id}", attemptId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attemptId").value(attemptId))
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.pointsAwarded").value(25))
                .andExpect(jsonPath("$.submittedAt").exists());

        mockMvc.perform(get("/api/pupils/{pupilId}/attempts", 12L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].attemptId").value(attemptId));
    }

    @Test
    void submit_whenRabbitMqDown_stillReturns201AndSavesAttempt() throws Exception {
        when(schoolClassClient.getPupil(12L))
                .thenReturn(new PupilClientResponse(12L, "Maya", "K.", "maya@eco.school", 5L, true));
        doThrow(new AmqpConnectException(new ConnectException("down")))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        String submitBody = """
                {
                  "pupilId": 12,
                  "answers": [
                    { "questionId": %d, "optionId": %d },
                    { "questionId": %d, "optionId": %d }
                  ]
                }
                """.formatted(q1Id, q1CorrectOptionId, q2Id, q2CorrectOptionId);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passed").value(true));

        assertThat(quizAttemptRepository.count()).isEqualTo(1);
    }

    @Test
    void submit_whenPupilNotFound_returns404AndSavesNothing() throws Exception {
        Request req = Request.create(Request.HttpMethod.GET, "/api/pupils/404", Map.of(), null,
                StandardCharsets.UTF_8, new RequestTemplate());
        when(schoolClassClient.getPupil(404L))
                .thenThrow(new FeignException.NotFound("not found", req, null, Map.of()));

        String submitBody = """
                {
                  "pupilId": 404,
                  "answers": [{ "questionId": %d, "optionId": %d }]
                }
                """.formatted(q1Id, q1CorrectOptionId);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isNotFound());

        assertThat(quizAttemptRepository.count()).isZero();
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void submit_whenPupilInactive_returns409AndSavesNothing() throws Exception {
        when(schoolClassClient.getPupil(13L))
                .thenReturn(new PupilClientResponse(13L, "Sami", "T.", "sami@eco.school", 5L, false));

        String submitBody = """
                {
                  "pupilId": 13,
                  "answers": [{ "questionId": %d, "optionId": %d }]
                }
                """.formatted(q1Id, q1CorrectOptionId);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isConflict());

        assertThat(quizAttemptRepository.count()).isZero();
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void submit_whenSchoolClassUnavailable_returns503AndSavesNothing() throws Exception {
        when(schoolClassClient.getPupil(14L)).thenThrow(new RuntimeException("Read timed out"));

        String submitBody = """
                {
                  "pupilId": 14,
                  "answers": [{ "questionId": %d, "optionId": %d }]
                }
                """.formatted(q1Id, q1CorrectOptionId);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isServiceUnavailable());

        assertThat(quizAttemptRepository.count()).isZero();
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void submit_whenInvalidAnswer_returns400AndSavesNothing() throws Exception {
        String submitBody = """
                {
                  "pupilId": 12,
                  "answers": [{ "questionId": %d, "optionId": 99999 }]
                }
                """.formatted(q1Id);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isBadRequest());

        assertThat(quizAttemptRepository.count()).isZero();
        verifyNoInteractions(schoolClassClient, rabbitTemplate);
    }

    @Test
    void submit_whenFailed_returns201PassedFalseAndPublishesNothing() throws Exception {
        when(schoolClassClient.getPupil(12L))
                .thenReturn(new PupilClientResponse(12L, "Maya", "K.", "maya@eco.school", 5L, true));

        String submitBody = """
                {
                  "pupilId": 12,
                  "answers": [{ "questionId": %d, "optionId": %d }]
                }
                """.formatted(q1Id, q1WrongOptionId);

        mockMvc.perform(post("/api/quizzes/{id}/submit", quizId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(0))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.passed").value(false))
                .andExpect(jsonPath("$.pointsAwarded").value(0));

        assertThat(quizAttemptRepository.count()).isEqualTo(1);
        verifyNoInteractions(rabbitTemplate);
    }
}
