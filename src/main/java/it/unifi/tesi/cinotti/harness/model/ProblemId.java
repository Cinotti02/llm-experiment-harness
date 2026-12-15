package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record ProblemId(DatasetSplit split, int sourceIndex) {

    public ProblemId {
        Objects.requireNonNull(split, "Dataset split must not be null");

        if (sourceIndex < 0) {
            throw new IllegalArgumentException("Source index must not be negative");
        }
    }
}