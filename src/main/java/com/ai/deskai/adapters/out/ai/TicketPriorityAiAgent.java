package com.ai.deskai.adapters.out.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TicketPriorityAiAgent {

    @SystemMessage(fromResource = "prompts/ticket_priority_system_prompt.txt")
    @UserMessage(fromResource = "prompts/ticket_priority_user_prompt.txt")
    TicketPriorityAiResponse evaluate(
            @V("title") String title,
            @V("description") String description
    );
}
