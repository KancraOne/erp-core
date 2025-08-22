package com.kancraone.erp_core.config.rabbitmq;

import com.kancraone.erp_core.config.properties.RabbitMQProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RabbitMQConfig {

    private final RabbitMQProperties rabbitMQProperties;

    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost(rabbitMQProperties.getHost());
        factory.setPort(rabbitMQProperties.getPort());
        factory.setUsername(rabbitMQProperties.getUsername());
        factory.setPassword(rabbitMQProperties.getPassword());
        factory.setVirtualHost(rabbitMQProperties.getVirtualHost());
        factory.setConnectionTimeout(rabbitMQProperties.getConnectionTimeout());
        factory.setRequestedHeartBeat(rabbitMQProperties.getRequestedHeartbeat());
        factory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        factory.setPublisherReturns(rabbitMQProperties.isPublisherReturns());
        
        log.info("RabbitMQ connection factory configured for host: {}:{}", 
                rabbitMQProperties.getHost(), rabbitMQProperties.getPort());
        
        return factory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        template.setMandatory(true);
        template.setRetryTemplate(retryTemplate());
        
        // Publisher confirms callback
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("Message confirmed: {}", correlationData);
            } else {
                log.error("Message not confirmed: {}, cause: {}", correlationData, cause);
            }
        });
        
        // Publisher returns callback
        template.setReturnsCallback(returned -> {
            log.error("Message returned: {}, reply: {}, exchange: {}, routing key: {}", 
                    returned.getMessage(), returned.getReplyText(), 
                    returned.getExchange(), returned.getRoutingKey());
        });
        
        return template;
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RetryTemplate retryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();
        
        // Retry policy
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy();
        retryPolicy.setMaxAttempts(rabbitMQProperties.getRetry().getMaxAttempts());
        retryTemplate.setRetryPolicy(retryPolicy);
        
        // Backoff policy
        ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        backOffPolicy.setInitialInterval(rabbitMQProperties.getRetry().getInitialInterval());
        backOffPolicy.setMultiplier(rabbitMQProperties.getRetry().getMultiplier());
        backOffPolicy.setMaxInterval(rabbitMQProperties.getRetry().getMaxInterval());
        retryTemplate.setBackOffPolicy(backOffPolicy);
        
        return retryTemplate;
    }

    @Bean
    public RabbitListenerContainerFactory<?> rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        factory.setRetryTemplate(retryTemplate());
        
        return factory;
    }

    // Main Exchange
    @Bean
    public TopicExchange mainExchange() {
        return ExchangeBuilder
                .topicExchange(rabbitMQProperties.getExchange().getName())
                .durable(rabbitMQProperties.getExchange().isDurable())
                .autoDelete(rabbitMQProperties.getExchange().isAutoDelete())
                .build();
    }

    // Dead Letter Exchange
    @Bean
    public TopicExchange deadLetterExchange() {
        return ExchangeBuilder
                .topicExchange(rabbitMQProperties.getExchange().getName() + ".dlx")
                .durable(true)
                .build();
    }

    // Example queues
    @Bean
    public Queue userQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".user")
                .ttl(rabbitMQProperties.getQueue().getTtl())
                .deadLetterExchange(rabbitMQProperties.getExchange().getName() + ".dlx")
                .deadLetterRoutingKey("user.dlq")
                .build();
    }

    @Bean
    public Queue orderQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".order")
                .ttl(rabbitMQProperties.getQueue().getTtl())
                .deadLetterExchange(rabbitMQProperties.getExchange().getName() + ".dlx")
                .deadLetterRoutingKey("order.dlq")
                .build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".notification")
                .ttl(rabbitMQProperties.getQueue().getTtl())
                .deadLetterExchange(rabbitMQProperties.getExchange().getName() + ".dlx")
                .deadLetterRoutingKey("notification.dlq")
                .build();
    }

    // Dead Letter Queues
    @Bean
    public Queue userDeadLetterQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".user.dlq")
                .build();
    }

    @Bean
    public Queue orderDeadLetterQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".order.dlq")
                .build();
    }

    @Bean
    public Queue notificationDeadLetterQueue() {
        return QueueBuilder
                .durable(rabbitMQProperties.getQueue().getPrefix() + ".notification.dlq")
                .build();
    }

    // Bindings
    @Bean
    public Binding userBinding() {
        return BindingBuilder
                .bind(userQueue())
                .to(mainExchange())
                .with("user.*");
    }

    @Bean
    public Binding orderBinding() {
        return BindingBuilder
                .bind(orderQueue())
                .to(mainExchange())
                .with("order.*");
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(mainExchange())
                .with("notification.*");
    }

    // Dead Letter Bindings
    @Bean
    public Binding userDeadLetterBinding() {
        return BindingBuilder
                .bind(userDeadLetterQueue())
                .to(deadLetterExchange())
                .with("user.dlq");
    }

    @Bean
    public Binding orderDeadLetterBinding() {
        return BindingBuilder
                .bind(orderDeadLetterQueue())
                .to(deadLetterExchange())
                .with("order.dlq");
    }

    @Bean
    public Binding notificationDeadLetterBinding() {
        return BindingBuilder
                .bind(notificationDeadLetterQueue())
                .to(deadLetterExchange())
                .with("notification.dlq");
    }
}
