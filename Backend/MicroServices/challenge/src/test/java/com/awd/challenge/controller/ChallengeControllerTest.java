package com.awd.challenge.controller;

import com.awd.challenge.config.RabbitConfig;
import com.awd.challenge.dto.SchoolClassDto;
import com.awd.challenge.dto.SubmissionReviewedEvent;
import com.awd.challenge.entity.Challenge;
import com.awd.challenge.entity.Submission;
import com.awd.challenge.feignClient.SchoolClassClient;
import com.awd.challenge.repository.ChallengeRepository;
import com.awd.challenge.repository.SubmissionRepository;
import com.awd.challenge.service.ChallengeService;
import feign.FeignException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChallengeController.class)
@Import(ChallengeService.class)
class ChallengeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChallengeRepository challengeRepository;

    @MockitoBean
    private SubmissionRepository submissionRepository;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @MockitoBean
    private SchoolClassClient schoolClassClient;

    private FeignException feignException(int status, String reason) {
        Request request = Request.create(
                Request.HttpMethod.GET,
                "http://SCHOOL-CLASS-SERVICE/api/classes/99",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                null
        );
        Response response = Response.builder()
                .status(status)
                .reason(reason)
                .request(request)
                .headers(Collections.emptyMap())
                .build();
        return FeignException.errorStatus("SchoolClassClient#findById(Long)", response);
    }

    @Test
    void submitReturns201WhenClassExists() throws Exception {
        Challenge challenge = new Challenge("Zero Waste", "Recycle plastic", "WASTE", 50);
        challenge.setId(1L);
        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));
        when(schoolClassClient.findById(1L))
                .thenReturn(new SchoolClassDto(1L, "3A", "3eme", "2026-2027", 1L, 25));
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/challenges/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"classId\":1,\"proofUrl\":\"https://example.com/proof.jpg\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.challengeId").value(1))
                .andExpect(jsonPath("$.classId").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(schoolClassClient).findById(1L);
        verify(submissionRepository).save(any(Submission.class));
    }

    @Test
    void submitReturns422WhenClassNotFound() throws Exception {
        Challenge challenge = new Challenge("Zero Waste", "Recycle plastic", "WASTE", 50);
        challenge.setId(1L);
        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));
        when(schoolClassClient.findById(99L)).thenThrow(feignException(404, "Not Found"));

        mockMvc.perform(post("/api/challenges/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"classId\":99,\"proofUrl\":\"https://example.com/proof.jpg\"}"))
                .andExpect(status().isUnprocessableEntity());

        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void submitReturns503WhenSchoolClassServiceUnavailable() throws Exception {
        Challenge challenge = new Challenge("Zero Waste", "Recycle plastic", "WASTE", 50);
        challenge.setId(1L);
        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));
        when(schoolClassClient.findById(1L)).thenThrow(feignException(503, "Service Unavailable"));

        mockMvc.perform(post("/api/challenges/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"classId\":1,\"proofUrl\":\"https://example.com/proof.jpg\"}"))
                .andExpect(status().isServiceUnavailable());

        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void reviewApprovedPublishesSubmissionApprovedEventWithClassIdAndPoints() throws Exception {
        Challenge challenge = new Challenge("Zero Waste", "Recycle plastic", "WASTE", 50);
        challenge.setId(1L);

        Submission submission = new Submission(1L, 3L, 7L, "https://example.com/proof.jpg", "Done");
        when(submissionRepository.findById(10L)).thenReturn(Optional.of(submission));
        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(patch("/api/submissions/10/review")
                        .param("approved", "true")
                        .param("teacherId", "42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.teacherId").value(42));

        ArgumentCaptor<SubmissionReviewedEvent> eventCaptor = ArgumentCaptor.forClass(SubmissionReviewedEvent.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.EXCHANGE_NAME),
                eq("submission.approved"),
                eventCaptor.capture()
        );

        SubmissionReviewedEvent published = eventCaptor.getValue();
        assertThat(published.challengeId()).isEqualTo(1L);
        assertThat(published.classId()).isEqualTo(3L);
        assertThat(published.pupilId()).isEqualTo(7L);
        assertThat(published.teacherId()).isEqualTo(42L);
        assertThat(published.points()).isEqualTo(50);
        assertThat(published.status()).isEqualTo("APPROVED");
    }
}
