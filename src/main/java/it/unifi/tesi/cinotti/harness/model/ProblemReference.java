package it.unifi.tesi.cinotti.harness.model;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;

import java.util.Objects;

public record ProblemReference(ProblemId id, RationalNumber answer) {

    public ProblemReference {
        Objects.requireNonNull(id, "Problem ID must not be null");
        Objects.requireNonNull(answer, "Reference answer must not be null");
    }
}