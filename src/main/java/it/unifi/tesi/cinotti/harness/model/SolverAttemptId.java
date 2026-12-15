package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record SolverAttemptId(CandidateId candidateId, int attemptNumber) {

    public SolverAttemptId {
        Objects.requireNonNull(candidateId, "Candidate ID must not be null");

        if (attemptNumber < 1) {
            throw new IllegalArgumentException("Attempt number must be positive");
        }
    }
}