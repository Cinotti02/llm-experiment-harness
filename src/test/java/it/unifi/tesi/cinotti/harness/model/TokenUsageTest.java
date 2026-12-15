package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenUsageTest {

    private static final OptionalInt MISSING_COUNT = OptionalInt.empty();
    private static final OptionalInt ZERO_COUNT = OptionalInt.of(0);
    private static final OptionalInt REPORTED_COUNT = OptionalInt.of(42);
    private static final OptionalInt NEGATIVE_COUNT = OptionalInt.of(-1);

    @Test
    void shouldPreserveInputCountWhenOutputCountIsMissing() {
        TokenUsage usage = new TokenUsage(REPORTED_COUNT, MISSING_COUNT);

        assertEquals(REPORTED_COUNT, usage.inputTokens());
        assertEquals(MISSING_COUNT, usage.outputTokens());
    }

    @Test
    void shouldPreserveOutputCountWhenInputCountIsMissing() {
        TokenUsage usage = new TokenUsage(MISSING_COUNT, REPORTED_COUNT);

        assertEquals(MISSING_COUNT, usage.inputTokens());
        assertEquals(REPORTED_COUNT, usage.outputTokens());
    }

    @Test
    void shouldDistinguishMissingCountsFromReportedZeros() {
        TokenUsage missingCounts = new TokenUsage(MISSING_COUNT, MISSING_COUNT);
        TokenUsage reportedZeros = new TokenUsage(ZERO_COUNT, ZERO_COUNT);

        assertEquals(MISSING_COUNT, missingCounts.inputTokens());
        assertEquals(MISSING_COUNT, missingCounts.outputTokens());
        assertEquals(ZERO_COUNT, reportedZeros.inputTokens());
        assertEquals(ZERO_COUNT, reportedZeros.outputTokens());
        assertNotEquals(missingCounts, reportedZeros);
    }

    @Test
    void shouldRejectNegativeCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> new TokenUsage(NEGATIVE_COUNT, MISSING_COUNT));
        assertThrows(IllegalArgumentException.class,
                () -> new TokenUsage(MISSING_COUNT, NEGATIVE_COUNT));
    }

    @Test
    void shouldRejectNullComponents() {
        assertThrows(NullPointerException.class,
                () -> new TokenUsage(null, MISSING_COUNT));
        assertThrows(NullPointerException.class,
                () -> new TokenUsage(MISSING_COUNT, null));
    }
}