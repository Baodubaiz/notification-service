package com.dat_viet_group.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.rabbitmq.exchange:notification.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.queue:notification.create.queue}")
    private String queueName;

    @Value("${app.rabbitmq.routing-key:notification.create}")
    private String routingKey;

    @Value("${app.rabbitmq.dlx:notification.dlx}")
    private String dlxName;

    @Value("${app.rabbitmq.dlq:notification.create.dlq}")
    private String dlqName;

    @Value("${app.rabbitmq.dlq-routing-key:notification.create.dead}")
    private String dlqRoutingKey;

    @Bean
    public DirectExchange notificationExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange notificationDlx() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(queueName)
                .withArgument("x-dead-letter-exchange", dlxName)
                .withArgument("x-dead-letter-routing-key", dlqRoutingKey)
                .build();
    }

    @Bean
    public Queue notificationDlq() {
        return QueueBuilder.durable(dlqName).build();
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(notificationExchange()).with(routingKey);
    }

    @Bean
    public Binding notificationDlqBinding() {
        return BindingBuilder.bind(notificationDlq()).to(notificationDlx()).with(dlqRoutingKey);
    }

    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
