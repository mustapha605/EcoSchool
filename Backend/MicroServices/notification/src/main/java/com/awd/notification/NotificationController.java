package com.awd.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
@Tag(name = "Notifications", description = "Endpoints for platform alerts and event notifications")
public class NotificationController {

    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>();

    @GetMapping("/notifications/hello")
    @Operation(summary = "Hello endpoint (Atelier Eureka/Observabilite)")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of("message", "hello I'm microservice notification"));
    }

    @GetMapping("/notifications")
    @Operation(summary = "List all received notifications")
    public ResponseEntity<List<Map<String, Object>>> all() {
        return ResponseEntity.ok(notifications);
    }

    @RabbitListener(queues = "notification.events")
    public void receive(Map<String, Object> event) {
        notifications.add(Map.of(
                "receivedAt", Instant.now().toString(),
                "event", event
        ));
    }
}
