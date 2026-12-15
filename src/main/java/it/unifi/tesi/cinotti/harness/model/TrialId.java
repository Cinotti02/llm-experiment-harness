package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record TrialId(String runId, ProblemId problemId, int repetitionNumber) {

    public TrialId {
        Objects.requireNonNull(runId, "Run ID must not be null");
        Objects.requireNonNull(problemId, "Problem ID must not be null");

        if (runId.isBlank()) {
            throw new IllegalArgumentException("Run ID must not be blank");
        }

        if (repetitionNumber < 1) {
            throw new IllegalArgumentException("Repetition number must be positive");
        }
    }
}