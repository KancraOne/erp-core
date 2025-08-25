package com.kancraone.erp_core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "rabbitmq")
public class RabbitMQProperties {

    private String host;
    private int port;
    private String username;
    private String password;
    private String virtualHost;
    private int connectionTimeout;
    private int requestedHeartbeat;
    private boolean publisherConfirms;
    private boolean publisherReturns;
    
    private Exchange exchange = new Exchange();
    private Queue queue = new Queue();
    private Retry retry = new Retry();

    @Data
    public static class Exchange {
        private String name = "erp.exchange";
        private String type = "topic";
        private boolean durable = true;
        private boolean autoDelete = false;
    }

    @Data
    public static class Queue {
        private String prefix = "erp.queue";
        private boolean durable = true;
        private boolean exclusive = false;
        private boolean autoDelete = false;
        private int ttl = 3600000; // 1 hour in milliseconds
    }

    @Data
    public static class Retry {
        private boolean enabled = true;
        private int maxAttempts = 3;
        private long initialInterval = 1000;
        private double multiplier = 2.0;
        private long maxInterval = 10000;
    }
}
