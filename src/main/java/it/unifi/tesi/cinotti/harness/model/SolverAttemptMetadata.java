package it.unifi.tesi.cinotti.harness.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public record SolverAttemptMetadata(
        SolverAttemptId id,
        Instant startedAt,
        Duration latency,
        TokenUsage tokenUsage,
        Optional<String> responseId,
        Optional<String> reportedModel,
        Optional<String> technicalFailureReason,
        Optional<String> technicalRawOutput
) {

    public SolverAttemptMetadata {
        Objects.requireNonNull(id, "Solver attempt ID must not be null");
        Objects.requireNonNull(startedAt, "Start time must not be null");
        Objects.requireNonNull(latency, "Latency must not be null");
        Objects.requireNonNull(tokenUsage, "Token usage must not be null");

        validateOptionalText(responseId, "Response ID");
        validateOptionalText(reportedModel, "Reported model");
        validateOptionalText(technicalFailureReason, "Technical failure reason");
        Objects.requireNonNull(technicalRawOutput, "Technical raw output must not be null");

        if (latency.isNegative()) {
            throw new IllegalArgumentException("Latency must not be negative");
        }

        if (technicalRawOutput.isPresent() && technicalFailureReason.isEmpty()) {
            throw new IllegalArgumentException(
                    "Technical raw output requires a technical failure reason"
            );
        }
    }

    private static void validateOptionalText(Optional<String> value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");

        if (value.isPresent() && value.get().isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}