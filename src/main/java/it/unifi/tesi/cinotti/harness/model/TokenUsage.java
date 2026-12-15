package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;
import java.util.OptionalInt;

public record TokenUsage(OptionalInt inputTokens, OptionalInt outputTokens) {

    public TokenUsage {
        validateCount(inputTokens, "Input token count");
        validateCount(outputTokens, "Output token count");
    }

    private static void validateCount(OptionalInt count, String fieldName) {
        Objects.requireNonNull(count, fieldName + " must not be null");

        if (count.isPresent() && count.getAsInt() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }
}