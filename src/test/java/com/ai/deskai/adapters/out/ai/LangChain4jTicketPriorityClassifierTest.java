package com.ai.deskai.adapters.out.ai;

import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.domain.model.TicketPriority;
import com.ai.deskai.features.port.out.ai.PriorityClassification;
import com.ai.deskai.features.port.out.ai.PriorityClassificationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

/**
 * O agent é mockado: estes testes não chamam a OpenAI. Eles cobrem o que o adapter faz por conta própria
 * (traduzir, validar, converter exceções e preencher o aiModel), não a qualidade da classificação.
 */
@ExtendWith(MockitoExtension.class)
public class LangChain4jTicketPriorityClassifierTest {

    private static final String MODEL = "gpt-test";

    @Mock
    private TicketPriorityAiAgent agent;

    private LangChain4jTicketPriorityClassifier classifier;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        classifier = new LangChain4jTicketPriorityClassifier(agent, MODEL);
        ticket = new Ticket(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Erro no login",
                Instant.now(),
                "Não consigo acessar o sistema",
                "hash",
                UUID.randomUUID()
        );
    }

    @Test
    public void shouldSendTitleAndDescriptionAndFillModelFromConfiguration() {
        Mockito.when(agent.evaluate("Erro no login", "Não consigo acessar o sistema"))
                .thenReturn(new TicketPriorityAiResponse(TicketPriority.HIGH, "Usuário bloqueado sem contorno"));

        PriorityClassification result = classifier.evaluate(ticket);

        Assertions.assertEquals(TicketPriority.HIGH, result.aiPriority());
        Assertions.assertEquals("Usuário bloqueado sem contorno", result.aiJustification());
        Assertions.assertEquals(MODEL, result.aiModel());   // vem da property, não do LLM
    }

    @Test
    public void shouldWrapAgentFailurePreservingTheOriginalCause() {
        RuntimeException openAiError = new RuntimeException("429 Too Many Requests");
        Mockito.when(agent.evaluate(Mockito.any(), Mockito.any())).thenThrow(openAiError);

        PriorityClassificationException ex =
                Assertions.assertThrows(PriorityClassificationException.class, () -> classifier.evaluate(ticket));

        Assertions.assertSame(openAiError, ex.getCause());   // sem isso o 401/429 some do log
        Assertions.assertTrue(ex.getMessage().contains(ticket.getId().toString()));
    }

    @Test
    public void shouldRejectNullResponse() {
        Mockito.when(agent.evaluate(Mockito.any(), Mockito.any())).thenReturn(null);

        Assertions.assertThrows(PriorityClassificationException.class, () -> classifier.evaluate(ticket));
    }

    @Test
    public void shouldRejectResponseWithoutPriority() {
        Mockito.when(agent.evaluate(Mockito.any(), Mockito.any()))
                .thenReturn(new TicketPriorityAiResponse(null, "justificativa"));

        Assertions.assertThrows(PriorityClassificationException.class, () -> classifier.evaluate(ticket));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n"})
    public void shouldRejectResponseWithoutJustification(String justification) {
        Mockito.when(agent.evaluate(Mockito.any(), Mockito.any()))
                .thenReturn(new TicketPriorityAiResponse(TicketPriority.LOW, justification));

        Assertions.assertThrows(PriorityClassificationException.class, () -> classifier.evaluate(ticket));
    }
}
