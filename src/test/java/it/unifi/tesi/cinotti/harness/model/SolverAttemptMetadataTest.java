package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolverAttemptMetadataTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);

    private static final SolverAttemptId ATTEMPT_ID =
            new SolverAttemptId(new CandidateId(TRIAL_ID, 1), 1);

    private static final Instant STARTED_AT = Instant.parse("2026-12-11T12:00:00Z");
    private static final TokenUsage UNKNOWN_USAGE =
            new TokenUsage(OptionalInt.empty(), OptionalInt.empty());

    @Test
    void shouldPreserveReportedMetadata() {
        Duration latency = Duration.ofMillis(120);
        TokenUsage usage = new TokenUsage(OptionalInt.of(42), OptionalInt.of(0));
        Optional<String> responseId = Optional.of("response-01");
        Optional<String> reportedModel = Optional.of("model-version");

        SolverAttemptMetadata metadata = new SolverAttemptMetadata(
                ATTEMPT_ID, STARTED_AT, latency, usage,
                responseId, reportedModel, Optional.empty(), Optional.empty()
        );

        assertEquals(ATTEMPT_ID, metadata.id());
        assertEquals(STARTED_AT, metadata.startedAt());
        assertEquals(latency, metadata.latency());
        assertEquals(usage, metadata.tokenUsage());
        assertEquals(responseId, metadata.responseId());
        assertEquals(reportedModel, metadata.reportedModel());
        assertTrue(metadata.technicalFailureReason().isEmpty());
    }

    @Test
    void shouldAllowMissingProviderDataAndPreserveEmptyTechnicalOutput() {
        Optional<String> reason = Optional.of("Connection closed early");
        Optional<String> rawOutput = Optional.of("");

        SolverAttemptMetadata metadata = createMetadata(Duration.ZERO, reason, rawOutput);

        assertEquals(Duration.ZERO, metadata.latency());
        assertEquals(UNKNOWN_USAGE, metadata.tokenUsage());
        assertTrue(metadata.responseId().isEmpty());
        assertTrue(metadata.reportedModel().isEmpty());
        assertEquals(reason, metadata.technicalFailureReason());
        assertEquals(rawOutput, metadata.technicalRawOutput());
    }

    @Test
    void shouldRejectNegativeLatency() {
        assertThrows(IllegalArgumentException.class, () -> createMetadata(
                Duration.ofNanos(-1), Optional.empty(), Optional.empty()
        ));
    }

    @Test
    void shouldRejectBlankTechnicalFailureReason() {
        assertThrows(IllegalArgumentException.class, () -> createMetadata(
                Duration.ZERO, Optional.of(" \t"), Optional.empty()
        ));
    }

    @Test
    void shouldRequireFailureReasonWhenTechnicalOutputIsPresent() {
        assertThrows(IllegalArgumentException.class, () -> createMetadata(
                Duration.ZERO, Optional.empty(), Optional.of("partial response")
        ));
    }

    private static SolverAttemptMetadata createMetadata(
            Duration latency,
            Optional<String> failureReason,
            Optional<String> rawOutput
    ) {
        return new SolverAttemptMetadata(
                ATTEMPT_ID, STARTED_AT, latency, UNKNOWN_USAGE,
                Optional.empty(), Optional.empty(), failureReason, rawOutput
        );
    }
}