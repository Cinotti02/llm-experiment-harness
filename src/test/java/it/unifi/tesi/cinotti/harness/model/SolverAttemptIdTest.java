package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolverAttemptIdTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);

    private static final CandidateId CANDIDATE_ID = new CandidateId(TRIAL_ID, 1);
    private static final int FIRST_ATTEMPT_NUMBER = 1;

    @Test
    void shouldGiveRetryADistinctIdForTheSameCandidate() {
        SolverAttemptId firstAttempt = new SolverAttemptId(CANDIDATE_ID, FIRST_ATTEMPT_NUMBER);
        SolverAttemptId retry = new SolverAttemptId(CANDIDATE_ID, FIRST_ATTEMPT_NUMBER + 1);

        assertEquals(CANDIDATE_ID, firstAttempt.candidateId());
        assertEquals(firstAttempt.candidateId(), retry.candidateId());
        assertEquals(FIRST_ATTEMPT_NUMBER, firstAttempt.attemptNumber());
        assertNotEquals(firstAttempt, retry);
    }

    @Test
    void shouldRejectNullCandidateId() {
        assertThrows(
                NullPointerException.class,
                () -> new SolverAttemptId(null, FIRST_ATTEMPT_NUMBER)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNonPositiveAttemptNumber(int attemptNumber) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SolverAttemptId(CANDIDATE_ID, attemptNumber)
        );
    }
}