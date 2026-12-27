package com.ai.deskai.evals;

import com.ai.deskai.domain.model.TicketPriority;

import java.util.List;
import java.util.Locale;

/**
 * Compara as respostas da IA com o gabarito e calcula as métricas de uma execução.
 */
public record EvalReport(String model, List<Result> results) {

    /**
     * @param actual prioridade dada pela IA, ou {@code null} se a chamada falhou
     * @param detail justificativa da IA, ou a mensagem de erro se a chamada falhou
     */
    public record Result(EvalCase evalCase, TicketPriority actual, String detail) {

        boolean failed() {
            return actual == null;
        }

        boolean correct() {
            return actual == evalCase.expected();
        }

        /** Um CRITICAL tratado como LOW ou MEDIUM: o erro mais caro, porque o incidente fica esperando na fila. */
        boolean severe() {
            return evalCase.expected() == TicketPriority.CRITICAL
                    && (actual == TicketPriority.LOW || actual == TicketPriority.MEDIUM);
        }
    }

    public long correct() {
        return results.stream().filter(Result::correct).count();
    }

    public long severeErrors() {
        return results.stream().filter(Result::severe).count();
    }

    /** Chamadas que falharam (timeout, 401, 429...). Com alguma falha, a nota não é confiável. */
    public long failures() {
        return results.stream().filter(Result::failed).count();
    }

    public double accuracy() {
        return results.isEmpty() ? 0 : (double) correct() / results.size();
    }

    public String format() {
        StringBuilder out = new StringBuilder();
        out.append("Modelo: ").append(model).append('\n');
        out.append(String.format(Locale.ROOT, "Acertos: %d/%d (%.0f%%)   Erros graves: %d   Falhas de chamada: %d%n",
                correct(), results.size(), accuracy() * 100, severeErrors(), failures()));

        appendConfusionMatrix(out);

        out.append("\nDIVERGÊNCIAS\n");
        if (correct() == results.size()) {
            out.append("nenhuma\n");
        }
        for (Result result : results) {
            if (result.correct()) {
                continue;
            }
            out.append("- ").append(result.evalCase().id())
                    .append(": esperado ").append(result.evalCase().expected())
                    .append(result.failed() ? ", a chamada falhou" : ", IA disse " + result.actual())
                    .append(result.severe() ? " [GRAVE]" : "").append('\n')
                    .append("  Humano: ").append(result.evalCase().reason()).append('\n')
                    .append(result.failed() ? "  Erro: " : "  IA: ").append(result.detail()).append('\n');
        }
        return out.toString();
    }

    private void appendConfusionMatrix(StringBuilder out) {
        out.append(String.format("%n%-22s", "esperado \\ IA disse"));
        for (TicketPriority actual : TicketPriority.values()) {
            out.append(String.format("%10s", actual));
        }
        out.append('\n');
        for (TicketPriority expected : TicketPriority.values()) {
            out.append(String.format("%-22s", expected));
            for (TicketPriority actual : TicketPriority.values()) {
                out.append(String.format("%10d", results.stream()
                        .filter(r -> r.evalCase().expected() == expected && r.actual() == actual)
                        .count()));
            }
            out.append('\n');
        }
    }
}
