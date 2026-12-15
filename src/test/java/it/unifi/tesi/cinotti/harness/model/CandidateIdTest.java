package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CandidateIdTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);

    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void shouldAcceptBothPositionBoundaries(int generationPosition) {
        CandidateId candidateId = new CandidateId(TRIAL_ID, generationPosition);

        assertEquals(TRIAL_ID, candidateId.trialId());
        assertEquals(generationPosition, candidateId.generationPosition());
    }

    @Test
    void shouldDistinguishPositionsInTheSameTrial() {
        CandidateId firstCandidate = new CandidateId(TRIAL_ID, 1);
        CandidateId secondCandidate = new CandidateId(TRIAL_ID, 2);

        assertNotEquals(firstCandidate, secondCandidate);
    }

    @Test
    void shouldRejectNullTrialId() {
        assertThrows(NullPointerException.class, () -> new CandidateId(null, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void shouldRejectPositionsOutsideThePool(int generationPosition) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CandidateId(TRIAL_ID, generationPosition)
        );
    }
}