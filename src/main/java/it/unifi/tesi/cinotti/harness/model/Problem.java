package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record Problem(ProblemId id, String question) {

    public Problem {
        Objects.requireNonNull(id, "Problem ID must not be null");
        Objects.requireNonNull(question, "Question must not be null");

        if (question.isBlank()) {
            throw new IllegalArgumentException("Question must not be blank");
        }
    }
}