package com.comp5348.app.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    // Queue names
    public static final String WAREHOUSE_RESERVE_QUEUE = "warehouse.reserve.queue";
    public static final String WAREHOUSE_RESPONSE_QUEUE = "warehouse.response.queue";
    public static final String WAREHOUSE_ROLLBACK_QUEUE = "warehouse.rollback.queue";
    public static final String WAREHOUSE_UPDATE_QUEUE = "warehouse.update.queue";
    public static final String STORE_LOG_QUEUE = "store.log.queue";

    // Exchange names
    public static final String WAREHOUSE_EXCHANGE = "warehouse.exchange";
    public static final String STORE_EXCHANGE = "store.exchange";

    // Routing keys
    public static final String WAREHOUSE_RESERVE_KEY = "warehouse.reserve";
    public static final String WAREHOUSE_RESPONSE_KEY = "warehouse.response";
    public static final String WAREHOUSE_ROLLBACK_KEY = "warehouse.rollback";
    public static final String WAREHOUSE_COMMIT_KEY = "warehouse.commit";

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }

    // Warehouse Reserve Queue
    @Bean
    public Queue warehouseReserveQueue() {
        return new Queue(WAREHOUSE_RESERVE_QUEUE, true);
    }

    // Warehouse Response Queue
    @Bean
    public Queue warehouseResponseQueue() {
        return new Queue(WAREHOUSE_RESPONSE_QUEUE, true);
    }

    // Warehouse Rollback Queue
    @Bean
    public Queue warehouseRollbackQueue() {
        return new Queue(WAREHOUSE_ROLLBACK_QUEUE, true);
    }

    // Warehouse Update Queue
    @Bean
    public Queue warehouseUpdateQueue() {
        return new Queue(WAREHOUSE_UPDATE_QUEUE, true);
    }

    // Store Log Queue
    @Bean
    public Queue storeLogQueue() {
        return new Queue(STORE_LOG_QUEUE, true);
    }

    // Warehouse Exchange
    @Bean
    public TopicExchange warehouseExchange() {
        return new TopicExchange(WAREHOUSE_EXCHANGE);
    }

    // Store Exchange
    @Bean
    public TopicExchange storeExchange() {
        return new TopicExchange(STORE_EXCHANGE);
    }

    // Bindings
    @Bean
    public Binding warehouseReserveBinding() {
        return BindingBuilder.bind(warehouseReserveQueue())
                .to(warehouseExchange())
                .with(WAREHOUSE_RESERVE_KEY);
    }

    @Bean
    public Binding warehouseResponseBinding() {
        return BindingBuilder.bind(warehouseResponseQueue())
                .to(warehouseExchange())
                .with(WAREHOUSE_RESPONSE_KEY);
    }

    @Bean
    public Binding warehouseRollbackBinding() {
        return BindingBuilder.bind(warehouseRollbackQueue())
                .to(warehouseExchange())
                .with(WAREHOUSE_ROLLBACK_KEY);
    }
}
