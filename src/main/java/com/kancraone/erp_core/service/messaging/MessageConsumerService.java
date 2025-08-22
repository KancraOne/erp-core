package com.kancraone.erp_core.service.messaging;

import com.kancraone.erp_core.service.messaging.MessagePublisherService.MessageWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageConsumerService {

    @RabbitListener(queues = "erp.queue.user")
    public void handleUserMessage(@Payload MessageWrapper message, 
                                 @Header Map<String, Object> headers) {
        try {
            log.info("Received user message - ID: {}, Routing Key: {}, Payload: {}", 
                    message.getMessageId(), message.getRoutingKey(), message.getPayload());
            
            // Process user-related messages here
            processUserMessage(message);
            
        } catch (Exception e) {
            log.error("Failed to process user message - ID: {}, Error: {}", 
                    message.getMessageId(), e.getMessage(), e);
            throw e; // Rethrow to trigger retry or dead letter queue
        }
    }

    @RabbitListener(queues = "erp.queue.order")
    public void handleOrderMessage(@Payload MessageWrapper message, 
                                  @Header Map<String, Object> headers) {
        try {
            log.info("Received order message - ID: {}, Routing Key: {}, Payload: {}", 
                    message.getMessageId(), message.getRoutingKey(), message.getPayload());
            
            // Process order-related messages here
            processOrderMessage(message);
            
        } catch (Exception e) {
            log.error("Failed to process order message - ID: {}, Error: {}", 
                    message.getMessageId(), e.getMessage(), e);
            throw e; // Rethrow to trigger retry or dead letter queue
        }
    }

    @RabbitListener(queues = "erp.queue.notification")
    public void handleNotificationMessage(@Payload MessageWrapper message, 
                                        @Header Map<String, Object> headers) {
        try {
            log.info("Received notification message - ID: {}, Routing Key: {}, Payload: {}", 
                    message.getMessageId(), message.getRoutingKey(), message.getPayload());
            
            // Process notification-related messages here
            processNotificationMessage(message);
            
        } catch (Exception e) {
            log.error("Failed to process notification message - ID: {}, Error: {}", 
                    message.getMessageId(), e.getMessage(), e);
            throw e; // Rethrow to trigger retry or dead letter queue
        }
    }

    // Dead Letter Queue Listeners
    @RabbitListener(queues = "erp.queue.user.dlq")
    public void handleUserDeadLetterMessage(@Payload MessageWrapper message, 
                                          @Header Map<String, Object> headers) {
        log.error("Received user dead letter message - ID: {}, Routing Key: {}, Payload: {}", 
                message.getMessageId(), message.getRoutingKey(), message.getPayload());
        
        // Handle failed user messages - could save to database, send alert, etc.
        handleDeadLetterMessage("USER", message);
    }

    @RabbitListener(queues = "erp.queue.order.dlq")
    public void handleOrderDeadLetterMessage(@Payload MessageWrapper message, 
                                           @Header Map<String, Object> headers) {
        log.error("Received order dead letter message - ID: {}, Routing Key: {}, Payload: {}", 
                message.getMessageId(), message.getRoutingKey(), message.getPayload());
        
        // Handle failed order messages
        handleDeadLetterMessage("ORDER", message);
    }

    @RabbitListener(queues = "erp.queue.notification.dlq")
    public void handleNotificationDeadLetterMessage(@Payload MessageWrapper message, 
                                                  @Header Map<String, Object> headers) {
        log.error("Received notification dead letter message - ID: {}, Routing Key: {}, Payload: {}", 
                message.getMessageId(), message.getRoutingKey(), message.getPayload());
        
        // Handle failed notification messages
        handleDeadLetterMessage("NOTIFICATION", message);
    }

    private void processUserMessage(MessageWrapper message) {
        String routingKey = message.getRoutingKey();
        Object payload = message.getPayload();
        
        if (routingKey.contains("created")) {
            log.info("Processing user created event: {}", payload);
            // Handle user creation logic
        } else if (routingKey.contains("updated")) {
            log.info("Processing user updated event: {}", payload);
            // Handle user update logic
        } else if (routingKey.contains("deleted")) {
            log.info("Processing user deleted event: {}", payload);
            // Handle user deletion logic
        } else {
            log.warn("Unknown user routing key: {}", routingKey);
        }
    }

    private void processOrderMessage(MessageWrapper message) {
        String routingKey = message.getRoutingKey();
        Object payload = message.getPayload();
        
        if (routingKey.contains("created")) {
            log.info("Processing order created event: {}", payload);
            // Handle order creation logic
        } else if (routingKey.contains("updated")) {
            log.info("Processing order updated event: {}", payload);
            // Handle order update logic
        } else if (routingKey.contains("cancelled")) {
            log.info("Processing order cancelled event: {}", payload);
            // Handle order cancellation logic
        } else {
            log.warn("Unknown order routing key: {}", routingKey);
        }
    }

    private void processNotificationMessage(MessageWrapper message) {
        String routingKey = message.getRoutingKey();
        Object payload = message.getPayload();
        
        if (routingKey.contains("email")) {
            log.info("Processing email notification: {}", payload);
            // Handle email notification logic
        } else if (routingKey.contains("sms")) {
            log.info("Processing SMS notification: {}", payload);
            // Handle SMS notification logic
        } else if (routingKey.contains("push")) {
            log.info("Processing push notification: {}", payload);
            // Handle push notification logic
        } else {
            log.warn("Unknown notification routing key: {}", routingKey);
        }
    }

    private void handleDeadLetterMessage(String messageType, MessageWrapper message) {
        log.error("Dead letter message received - Type: {}, ID: {}, Routing Key: {}", 
                messageType, message.getMessageId(), message.getRoutingKey());
        
        // You can implement various strategies here:
        // 1. Save to database for manual review
        // 2. Send alert to administrators
        // 3. Attempt alternative processing
        // 4. Log for analysis
        
        // For now, just log the details
        log.error("Dead letter message details - Timestamp: {}, Payload: {}", 
                message.getTimestamp(), message.getPayload());
    }
}
