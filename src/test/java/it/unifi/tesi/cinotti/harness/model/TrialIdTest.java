package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrialIdTest {

    private static final String RUN_ID = "pilot-01";
    private static final ProblemId PROBLEM_ID =
            new ProblemId(DatasetSplit.TRAIN, 0);
    private static final int FIRST_REPETITION = 1;

    @Test
    void shouldPreserveTheComponentsOfTheFirstRepetition() {
        TrialId trialId = new TrialId(RUN_ID, PROBLEM_ID, FIRST_REPETITION);

        assertEquals(RUN_ID, trialId.runId());
        assertEquals(PROBLEM_ID, trialId.problemId());
        assertEquals(FIRST_REPETITION, trialId.repetitionNumber());
    }

    @Test
    void shouldRejectNullRunId() {
        assertThrows(
                NullPointerException.class,
                () -> new TrialId(null, PROBLEM_ID, FIRST_REPETITION)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t"})
    void shouldRejectBlankRunId(String runId) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TrialId(runId, PROBLEM_ID, FIRST_REPETITION)
        );
    }

    @Test
    void shouldRejectNullProblemId() {
        assertThrows(
                NullPointerException.class,
                () -> new TrialId(RUN_ID, null, FIRST_REPETITION)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNonPositiveRepetitionNumber(int repetitionNumber) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TrialId(RUN_ID, PROBLEM_ID, repetitionNumber)
        );
    }
}