package com.kancraone.erp_core.controller;

import com.kancraone.erp_core.service.messaging.MessagePublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test/rabbitmq")
@RequiredArgsConstructor
public class RabbitMQTestController {

    private final MessagePublisherService messagePublisherService;

    @PostMapping("/user")
    public ResponseEntity<Map<String, Object>> publishUserMessage(@RequestBody Map<String, Object> request) {
        try {
            String event = request.getOrDefault("event", "created").toString();
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", request.getOrDefault("userId", "user-123"));
            payload.put("username", request.getOrDefault("username", "testuser"));
            payload.put("email", request.getOrDefault("email", "test@example.com"));
            payload.put("timestamp", LocalDateTime.now());

            messagePublisherService.publishUserEvent(event, payload);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User message published successfully");
            response.put("event", event);
            response.put("payload", payload);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to publish user message", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to publish user message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> publishOrderMessage(@RequestBody Map<String, Object> request) {
        try {
            String event = request.getOrDefault("event", "created").toString();
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", request.getOrDefault("orderId", "order-123"));
            payload.put("customerId", request.getOrDefault("customerId", "customer-456"));
            payload.put("amount", request.getOrDefault("amount", 100.50));
            payload.put("status", request.getOrDefault("status", "PENDING"));
            payload.put("timestamp", LocalDateTime.now());

            messagePublisherService.publishOrderEvent(event, payload);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order message published successfully");
            response.put("event", event);
            response.put("payload", payload);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to publish order message", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to publish order message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/notification")
    public ResponseEntity<Map<String, Object>> publishNotificationMessage(@RequestBody Map<String, Object> request) {
        try {
            String event = request.getOrDefault("event", "email").toString();
            Map<String, Object> payload = new HashMap<>();
            payload.put("notificationId", request.getOrDefault("notificationId", "notif-789"));
            payload.put("recipient", request.getOrDefault("recipient", "user@example.com"));
            payload.put("subject", request.getOrDefault("subject", "Test Notification"));
            payload.put("message", request.getOrDefault("message", "This is a test notification"));
            payload.put("timestamp", LocalDateTime.now());

            messagePublisherService.publishNotificationEvent(event, payload);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification message published successfully");
            response.put("event", event);
            response.put("payload", payload);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to publish notification message", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to publish notification message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/delayed")
    public ResponseEntity<Map<String, Object>> publishDelayedMessage(@RequestBody Map<String, Object> request) {
        try {
            String routingKey = request.getOrDefault("routingKey", "user.delayed").toString();
            long delayMillis = Long.parseLong(request.getOrDefault("delayMillis", "5000").toString());
            
            Map<String, Object> payload = new HashMap<>();
            payload.put("message", request.getOrDefault("message", "This is a delayed message"));
            payload.put("scheduledTime", LocalDateTime.now().plusSeconds(delayMillis / 1000));
            payload.put("timestamp", LocalDateTime.now());

            messagePublisherService.publishDelayedMessage(routingKey, payload, delayMillis);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delayed message published successfully");
            response.put("routingKey", routingKey);
            response.put("delayMillis", delayMillis);
            response.put("payload", payload);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to publish delayed message", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to publish delayed message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/custom")
    public ResponseEntity<Map<String, Object>> publishCustomMessage(@RequestBody Map<String, Object> request) {
        try {
            String routingKey = request.get("routingKey").toString();
            Object payload = request.get("payload");

            messagePublisherService.publishMessage(routingKey, payload);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Custom message published successfully");
            response.put("routingKey", routingKey);
            response.put("payload", payload);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to publish custom message", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to publish custom message: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
