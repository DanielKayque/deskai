package com.ai.deskai.evals;

import com.ai.deskai.domain.model.TicketPriority;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Testa a conta das métricas com respostas fixas. Não chama a OpenAI, então roda no {@code test} normal.
 */
public class EvalReportTest {

    @Test
    public void shouldCountCorrectSevereAndFailedResults() {
        EvalReport report = new EvalReport("gpt-test", List.of(
                result("acerto", TicketPriority.LOW, TicketPriority.LOW),
                result("grave", TicketPriority.CRITICAL, TicketPriority.MEDIUM),
                result("critical-como-high", TicketPriority.CRITICAL, TicketPriority.HIGH),
                result("falha", TicketPriority.CRITICAL, null)
        ));

        Assertions.assertEquals(1, report.correct());
        Assertions.assertEquals(0.25, report.accuracy());
        Assertions.assertEquals(1, report.severeErrors());   // CRITICAL como HIGH e falha não são erro grave
        Assertions.assertEquals(1, report.failures());
    }

    @Test
    public void shouldListOnlyDivergencesInTheReport() {
        String text = new EvalReport("gpt-test", List.of(
                result("acerto", TicketPriority.LOW, TicketPriority.LOW),
                result("grave", TicketPriority.CRITICAL, TicketPriority.LOW)
        )).format();

        Assertions.assertTrue(text.contains("Acertos: 1/2 (50%)"));
        Assertions.assertTrue(text.contains("- grave: esperado CRITICAL, IA disse LOW [GRAVE]"));
        Assertions.assertFalse(text.contains("- acerto"));
    }

    private static EvalReport.Result result(String id, TicketPriority expected, TicketPriority actual) {
        return new EvalReport.Result(new EvalCase(id, "título", "descrição", expected, "motivo"), actual, "detalhe");
    }
}
