package com.ai.deskai.adapters.out.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopology {

    public static final String EXCHANGE = "deskai.tickets";
    public static final String PROCESSING_QUEUE = "deskai.tickets.processing";
    public static final String TICKET_CREATED_ROUTING_KEY = "ticket.created";
    public static final String DEAD_LETTER_EXCHANGE = "deskai.tickets.dlx";
    public static final String DEAD_LETTER_QUEUE = "deskai.tickets.dlq";
    public static final String DEAD_LETTER_ROUTING_KEY = "processing.tickets.dead.letter.rk";

    @Bean
    public Declarables rabbitTopologyDeclarables(){
        TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);

        DirectExchange dlx = new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);

        Queue processingQueue = QueueBuilder
                .durable(PROCESSING_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(DEAD_LETTER_ROUTING_KEY)
                .build();

        Queue deadLetterQueue = QueueBuilder.durable(DEAD_LETTER_QUEUE).build();

        return new Declarables(
                exchange, dlx, processingQueue, deadLetterQueue,
        BindingBuilder.bind(processingQueue).to(exchange).with(TICKET_CREATED_ROUTING_KEY),
        BindingBuilder.bind(deadLetterQueue).to(dlx).with(DEAD_LETTER_ROUTING_KEY));
    }
}
