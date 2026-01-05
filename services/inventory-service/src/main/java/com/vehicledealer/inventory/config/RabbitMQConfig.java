package com.vehicledealer.inventory.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_PUBLISH = "inventory.integration.publish";
    public static final String QUEUE_DLQ = "inventory.integration.publish.dlq";
    public static final String EXCHANGE_DLQ = "inventory.integration.dlq.exchange";

    // 1. A Fila Principal (Onde o trabalho acontece)
    @Bean
    public Queue publishQueue() {
        return QueueBuilder.durable(QUEUE_PUBLISH)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLQ) // Se der erro, manda pra cá
                .withArgument("x-dead-letter-routing-key", QUEUE_DLQ)
                .build();
    }

    // 2. A Fila de Espera (DLQ - Onde a mensagem descansa antes de tentar de novo)
    @Bean
    public Queue dlqQueue() {
        return QueueBuilder.durable(QUEUE_DLQ)
                .withArgument("x-dead-letter-exchange", "") // Quando expirar, volta pra fila principal (default
                                                            // exchange)
                .withArgument("x-dead-letter-routing-key", QUEUE_PUBLISH)
                .withArgument("x-message-ttl", 300000) // 5 minutos de castigo (TTL)
                .build();
    }

    // 3. O Exchange da DLQ
    @Bean
    public DirectExchange dlqExchange() {
        return new DirectExchange(EXCHANGE_DLQ);
    }

    // 4. Binding (Cola tudo)
    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue()).to(dlqExchange()).with(QUEUE_DLQ);
    }

    // 5. Conversor JSON (Pra não mandar byte array feio)
    @Bean
    public Jackson2JsonMessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter());
        return template;
    }
}
