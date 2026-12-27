package com.ai.deskai.evals;

import com.ai.deskai.adapters.out.ai.AssistantConfig;
import com.ai.deskai.adapters.out.ai.LangChain4jTicketPriorityClassifier;
import com.ai.deskai.domain.model.Ticket;
import com.ai.deskai.features.port.out.ai.PriorityClassification;
import com.ai.deskai.features.port.out.ai.PriorityClassificationException;
import com.ai.deskai.features.port.out.ai.TicketPriorityClassifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mede a qualidade do prompt e do modelo configurados, comparando a IA com o gabarito humano.
 * <p>
 * Chama a OpenAI de verdade (uma chamada paga por caso), por isso fica fora do {@code test}: rode com
 * {@code ./gradlew evalTest}. Só o classificador sobe no contexto, então não precisa de banco nem de RabbitMQ.
 */
@Tag("eval")
@SpringBootTest(
        classes = {AssistantConfig.class, LangChain4jTicketPriorityClassifier.class},
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
public class TicketPriorityEvalTest {

    private static final String DATASET = "/evals/ticket_priority.json";
    private static final Path REPORTS_DIR = Path.of("build", "reports", "evals");

    @Autowired
    private TicketPriorityClassifier classifier;

    @Value("${openai.model}")
    private String model;

    @Test
    public void shouldMatchHumanPriorities() throws IOException {
        int runs = Integer.getInteger("eval.runs", 1);
        double minAccuracy = Double.parseDouble(System.getProperty("eval.minAccuracy", "0"));
        Assertions.assertTrue(runs > 0, "eval.runs deve ser maior que zero");

        List<EvalCase> cases = loadCases();
        List<EvalReport> reports = new ArrayList<>();
        StringBuilder output = new StringBuilder();

        for (int run = 1; run <= runs; run++) {
            EvalReport report = new EvalReport(model, cases.stream().map(this::evaluate).toList());
            reports.add(report);
            output.append("\n===== Execução ").append(run).append('/').append(runs).append(" =====\n")
                    .append(report.format());
        }

        double averageAccuracy = reports.stream().mapToDouble(EvalReport::accuracy).average().orElse(0);
        long severeErrors = reports.stream().mapToLong(EvalReport::severeErrors).sum();
        long failures = reports.stream().mapToLong(EvalReport::failures).sum();
        output.append(String.format("%nMédia de acertos: %.0f%%   Erros graves no total: %d%n",
                averageAccuracy * 100, severeErrors));

        // Publica antes dos asserts: é quando o teste falha que o relatório mais interessa.
        System.out.println(output);
        System.out.println("Relatório salvo em " + save(output.toString()).toAbsolutePath());

        Assertions.assertEquals(0, failures, "Houve chamadas à IA que falharam: a nota não é confiável");

        // Sem mínimo definido, a execução só mede (é assim que se descobre a baseline).
        if (minAccuracy > 0) {
            Assertions.assertTrue(averageAccuracy >= minAccuracy,
                    "Acurácia média " + averageAccuracy + " abaixo do mínimo " + minAccuracy);
            Assertions.assertEquals(0, severeErrors, "Tickets CRITICAL foram classificados como LOW ou MEDIUM");
        }
    }

    private EvalReport.Result evaluate(EvalCase evalCase) {
        // O expected fica de fora: a IA só recebe o que receberia em produção.
        Ticket ticket = new Ticket(UUID.randomUUID(), UUID.randomUUID(), evalCase.title(), Instant.now(),
                evalCase.description(), "hash", UUID.randomUUID());
        try {
            PriorityClassification answer = classifier.evaluate(ticket);
            return new EvalReport.Result(evalCase, answer.aiPriority(), answer.aiJustification());
        } catch (PriorityClassificationException e) {
            return new EvalReport.Result(evalCase, null, String.valueOf(e.getCause() != null ? e.getCause() : e));
        }
    }

    private static List<EvalCase> loadCases() throws IOException {
        try (InputStream json = TicketPriorityEvalTest.class.getResourceAsStream(DATASET)) {
            Assertions.assertNotNull(json, "Dataset não encontrado: " + DATASET);
            List<EvalCase> cases = List.of(JsonMapper.builder().build().readValue(json, EvalCase[].class));
            Assertions.assertFalse(cases.isEmpty(), "Dataset vazio");
            cases.forEach(c -> Assertions.assertNotNull(c.expected(), "Caso sem expected: " + c.id()));
            return cases;
        }
    }

    private static Path save(String content) throws IOException {
        Files.createDirectories(REPORTS_DIR);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        return Files.writeString(REPORTS_DIR.resolve("ticket-priority_" + timestamp + ".txt"), content);
    }
}
