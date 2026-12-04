package com.awd.challenge.controller;

import com.awd.challenge.entity.Challenge;
import com.awd.challenge.entity.Submission;
import com.awd.challenge.service.ChallengeService;
import feign.FeignException;
import feign.codec.DecodeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Challenges", description = "Endpoints for managing eco-challenges and submissions")
public class ChallengeController {

    private final ChallengeService service;

    public ChallengeController(ChallengeService service) {
        this.service = service;
    }

    @GetMapping({"/challenges/hello", "/challenge/hello"})
    @Operation(summary = "Hello endpoint (Atelier Eureka/Observabilite)")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice challenge"));
    }

    @GetMapping("/challenges")
    @Operation(summary = "List all eco-challenges")
    public List<Challenge> getChallenges() {
        return service.findAll();
    }

    @PostMapping("/challenges")
    @Operation(summary = "Create an eco-challenge")
    public ResponseEntity<Challenge> createChallenge(@Valid @RequestBody Challenge challenge) {
        return new ResponseEntity<>(service.create(challenge), HttpStatus.CREATED);
    }

    @GetMapping("/challenges/{id}")
    @Operation(summary = "Get challenge details by ID")
    public Challenge getChallengeById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping("/challenges/{id}/submissions")
    public ResponseEntity<Submission> submit(@PathVariable Long id, @Valid @RequestBody Submission s) {
        return new ResponseEntity<>(service.submit(id, s), HttpStatus.CREATED);
    }

    @PatchMapping("/submissions/{id}/review")
    public Submission review(@PathVariable Long id,
                             @RequestParam boolean approved,
                             @RequestParam Long teacherId) {
        return service.review(id, approved, teacherId);
    }

    // school-class a répondu 404 -> Feign lève FeignException.NotFound -> on retourne 422 Unprocessable Entity
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, String>> schoolClassNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of("error", "Classe introuvable dans le microservice SCHOOL-CLASS-SERVICE"));
    }

    // school-class a répondu, mais son JSON n'a pas pu être converti -> 502 Bad Gateway
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, String>> schoolClassUnreadable(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", "Réponse de SCHOOL-CLASS-SERVICE illisible : " + e.getMessage()));
    }

    // school-class arrêté ou absent d'Eureka -> 503 Service Unavailable
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> schoolClassUnavailable(FeignException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Microservice SCHOOL-CLASS-SERVICE indisponible : " + e.getMessage()));
    }
}