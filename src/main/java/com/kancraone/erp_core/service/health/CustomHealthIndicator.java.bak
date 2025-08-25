package com.kancraone.erp_core.service.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.actuator.health.Health;
import org.springframework.boot.actuator.health.HealthIndicator;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Properties;

@Slf4j
@Component("customHealthIndicator")
@RequiredArgsConstructor
public class CustomHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitAdmin rabbitAdmin;

    @Override
    public Health health() {
        Health.Builder healthBuilder = Health.up();

        // Check Database
        try {
            checkDatabase();
            healthBuilder.withDetail("database", "UP");
        } catch (Exception e) {
            log.error("Database health check failed", e);
            healthBuilder.down().withDetail("database", "DOWN - " + e.getMessage());
        }

        // Check Redis
        try {
            checkRedis();
            healthBuilder.withDetail("redis", "UP");
        } catch (Exception e) {
            log.error("Redis health check failed", e);
            healthBuilder.down().withDetail("redis", "DOWN - " + e.getMessage());
        }

        // Check RabbitMQ
        try {
            checkRabbitMQ();
            healthBuilder.withDetail("rabbitmq", "UP");
        } catch (Exception e) {
            log.error("RabbitMQ health check failed", e);
            healthBuilder.down().withDetail("rabbitmq", "DOWN - " + e.getMessage());
        }

        return healthBuilder.build();
    }

    private void checkDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.isValid(5)) {
                throw new RuntimeException("Database connection is not valid");
            }
        }
    }

    private void checkRedis() {
        try {
            redisTemplate.opsForValue().set("health:check", "ping");
            String result = (String) redisTemplate.opsForValue().get("health:check");
            if (!"ping".equals(result)) {
                throw new RuntimeException("Redis ping test failed");
            }
            redisTemplate.delete("health:check");
        } catch (Exception e) {
            throw new RuntimeException("Redis connection failed: " + e.getMessage());
        }
    }

    private void checkRabbitMQ() {
        try {
            Properties properties = rabbitAdmin.getQueueProperties("erp.queue.user");
            if (properties == null) {
                throw new RuntimeException("Unable to get RabbitMQ queue properties");
            }
        } catch (Exception e) {
            throw new RuntimeException("RabbitMQ connection failed: " + e.getMessage());
        }
    }
}
