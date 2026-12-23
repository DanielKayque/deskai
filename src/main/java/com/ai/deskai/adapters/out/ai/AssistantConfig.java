package com.ai.deskai.adapters.out.ai;

import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Set;

@Configuration
public class AssistantConfig {

    @Bean
    public ChatModel ticketPriorityChatModel(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.model}") String model,
            @Value("${openai.timeout:30s}") Duration timeout
    ) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(model)
                .timeout(timeout)
                .maxRetries(0)
                .supportedCapabilities(Set.of(Capability.RESPONSE_FORMAT_JSON_SCHEMA))
                .strictJsonSchema(true)
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    @Bean
    TicketPriorityAiAgent ticketPriorityAiAgent(ChatModel ticketPriorityChatModel) {
        return AiServices.builder(TicketPriorityAiAgent.class)
                .chatModel(ticketPriorityChatModel)
                .build();
    }
}
