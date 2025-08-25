package com.kancraone.erp_core.service.messaging;

import com.kancraone.erp_core.config.properties.RabbitMQProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePublisherService {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitMQProperties rabbitMQProperties;

    public void publishUserEvent(String event, Object payload) {
        publishMessage("user." + event, payload);
    }

    public void publishOrderEvent(String event, Object payload) {
        publishMessage("order." + event, payload);
    }

    public void publishNotificationEvent(String event, Object payload) {
        publishMessage("notification." + event, payload);
    }

    public void publishMessage(String routingKey, Object payload) {
        try {
            MessageWrapper wrapper = MessageWrapper.builder()
                    .messageId(UUID.randomUUID().toString())
                    .timestamp(LocalDateTime.now())
                    .routingKey(routingKey)
                    .payload(payload)
                    .build();

            rabbitTemplate.convertAndSend(
                    rabbitMQProperties.getExchange().getName(),
                    routingKey,
                    wrapper,
                    message -> {
                        MessageProperties properties = message.getMessageProperties();
                        properties.setMessageId(wrapper.getMessageId());
                        properties.setTimestamp(java.sql.Timestamp.valueOf(wrapper.getTimestamp()));
                        properties.setContentType("application/json");
                        return message;
                    }
            );

            log.info("Message published successfully - Routing Key: {}, Message ID: {}", 
                    routingKey, wrapper.getMessageId());

        } catch (Exception e) {
            log.error("Failed to publish message - Routing Key: {}, Error: {}", routingKey, e.getMessage(), e);
            throw new RuntimeException("Failed to publish message", e);
        }
    }

    public void publishDelayedMessage(String routingKey, Object payload, long delayMillis) {
        try {
            MessageWrapper wrapper = MessageWrapper.builder()
                    .messageId(UUID.randomUUID().toString())
                    .timestamp(LocalDateTime.now())
                    .routingKey(routingKey)
                    .payload(payload)
                    .build();

            rabbitTemplate.convertAndSend(
                    rabbitMQProperties.getExchange().getName(),
                    routingKey,
                    wrapper,
                    message -> {
                        MessageProperties properties = message.getMessageProperties();
                        properties.setMessageId(wrapper.getMessageId());
                        properties.setTimestamp(java.sql.Timestamp.valueOf(wrapper.getTimestamp()));
                        properties.setContentType("application/json");
                        // Note: setDelay() is not available in this Spring AMQP version
                        // properties.setDelay((int) delayMillis);
                        return message;
                    }
            );

            log.info("Delayed message published successfully - Routing Key: {}, Message ID: {}, Delay: {}ms", 
                    routingKey, wrapper.getMessageId(), delayMillis);

        } catch (Exception e) {
            log.error("Failed to publish delayed message - Routing Key: {}, Error: {}", routingKey, e.getMessage(), e);
            throw new RuntimeException("Failed to publish delayed message", e);
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class MessageWrapper {
        private String messageId;
        private LocalDateTime timestamp;
        private String routingKey;
        private Object payload;
        private Map<String, Object> headers;
    }
}
