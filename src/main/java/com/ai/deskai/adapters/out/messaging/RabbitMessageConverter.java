package com.ai.deskai.adapters.out.messaging;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMessageConverter {

    @Bean
    private MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter("");
    }
}
