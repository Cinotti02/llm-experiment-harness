package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;

public record SolverOutput(String answer, String explanation) {

    public SolverOutput {
        Objects.requireNonNull(answer, "Answer must not be null");
        Objects.requireNonNull(explanation, "Explanation must not be null");
    }
}