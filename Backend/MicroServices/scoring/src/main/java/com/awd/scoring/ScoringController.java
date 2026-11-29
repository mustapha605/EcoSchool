package com.awd.scoring;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
@Tag(name = "Scoring", description = "Endpoints for managing class eco-scores and leaderboards")
public class ScoringController {

    private final Map<String, Integer> scores = new ConcurrentHashMap<>();

    @GetMapping("/scoring/hello")
    @Operation(summary = "Hello endpoint")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice scoring"));
    }

    @GetMapping("/scoring/leaderboard")
    @Operation(summary = "Get school leaderboard ordered by total points")
    public ResponseEntity<List<Map<String, Object>>> leaderboard() {
        List<Map<String, Object>> result = scores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(e -> Map.<String, Object>of("classId", e.getKey(), "totalPoints", e.getValue()))
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/scoring/{classId}")
    @Operation(summary = "Get score for a specific classroom")
    public ResponseEntity<Map<String, Object>> score(@PathVariable String classId) {
        return ResponseEntity.ok(Map.of("classId", classId, "totalPoints", scores.getOrDefault(classId, 0)));
    }

    @RabbitListener(queues = "scoring.events")
    public void onEvent(Map<String, Object> event) {
        if (!event.containsKey("classId") || !event.containsKey("points")) return;
        String classId = String.valueOf(event.get("classId"));
        int points = ((Number) event.get("points")).intValue();
        scores.merge(classId, points, Integer::sum);
    }
}
