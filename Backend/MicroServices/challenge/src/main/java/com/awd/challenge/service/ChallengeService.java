package com.awd.challenge.service;

import com.awd.challenge.config.RabbitConfig;
import com.awd.challenge.dto.SubmissionReviewedEvent;
import com.awd.challenge.entity.Challenge;
import com.awd.challenge.entity.Submission;
import com.awd.challenge.feignClient.SchoolClassClient;
import com.awd.challenge.repository.ChallengeRepository;
import com.awd.challenge.repository.SubmissionRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class ChallengeService {

    private final ChallengeRepository repository;
    private final SubmissionRepository submissionRepository;
    private final RabbitTemplate rabbitTemplate;
    private final SchoolClassClient schoolClassClient;

    public ChallengeService(ChallengeRepository repository,
                            SubmissionRepository submissionRepository,
                            RabbitTemplate rabbitTemplate,
                            SchoolClassClient schoolClassClient) {
        this.repository = repository;
        this.submissionRepository = submissionRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.schoolClassClient = schoolClassClient;
    }

    public List<Challenge> findAll() {
        return repository.findAll();
    }

    public Challenge findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Challenge " + id + " introuvable"));
    }

    @Transactional
    public Challenge create(Challenge challenge) {
        if (challenge.getStartDate() != null && challenge.getEndDate() != null
                && challenge.getEndDate().isBefore(challenge.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "endDate doit être postérieure à startDate");
        }
        challenge.setId(null);
        challenge.setStatus("ACTIVE");

        Challenge saved = repository.save(challenge);
        rabbitTemplate.convertAndSend("eco.events", "challenge.created",
                Map.of("challengeId", saved.getId()));
        return saved;
    }

    @Transactional
    public Submission submit(Long challengeId, Submission s) {
        findById(challengeId); // 404 si le challenge n'existe pas
        if (s.getClassId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "classId est obligatoire");
        }
        // Vérification synchrone via OpenFeign + Eureka que la classe existe dans SCHOOL-CLASS-SERVICE
        schoolClassClient.findById(s.getClassId());

        s.setChallengeId(challengeId);
        s.setStatus("PENDING");
        return submissionRepository.save(s);
    }

    @Transactional
    public Submission review(Long submissionId, boolean approved, Long teacherId) {
        Submission s = submissionRepository.findById(submissionId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission introuvable"));
        Challenge challenge = findById(s.getChallengeId());
        s.setStatus(approved ? "APPROVED" : "REJECTED");
        s.setTeacherId(teacherId);
        Submission saved = submissionRepository.save(s);

        int points = approved && challenge.getTargetPoints() != null ? challenge.getTargetPoints() : 0;
        SubmissionReviewedEvent event = new SubmissionReviewedEvent(
                saved.getId(),
                saved.getChallengeId(),
                saved.getClassId(),
                saved.getPupilId(),
                saved.getTeacherId(),
                points,
                saved.getStatus()
        );
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_NAME,
                "submission." + saved.getStatus().toLowerCase(),
                event
        );
        return saved;
    }
}