package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;

import java.util.Objects;

public record ValidatedSolverOutput(RationalNumber answer, String explanation) {

    public ValidatedSolverOutput {
        Objects.requireNonNull(answer, "Answer must not be null");
        Objects.requireNonNull(explanation, "Explanation must not be null");

        if (explanation.isBlank()) {
            throw new IllegalArgumentException("Explanation must not be blank");
        }
    }
}
