package it.unifi.tesi.cinotti.harness.model;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CandidateTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);

    private static final CandidateId FIRST_CANDIDATE_ID =
            new CandidateId(TRIAL_ID, 1);

    private static final CandidateOutcome INVALID_OUTPUT =
            new CandidateOutcome.InvalidOutput(
                    "", CandidateOutcome.ValidationStage.PARSING
            );

    @Test
    void shouldPreserveIdAndInvalidOutcome() {
        Candidate candidate = new Candidate(FIRST_CANDIDATE_ID, INVALID_OUTPUT);

        assertEquals(FIRST_CANDIDATE_ID, candidate.id());
        assertEquals(INVALID_OUTPUT, candidate.outcome());
    }

    @Test
    void shouldKeepDistinctCandidatesWithTheSameValidOutcome() {
        CandidateOutcome validOutput = new CandidateOutcome.Valid(
                "{\"answer\":\"2\",\"explanation\":\"One plus one equals two.\"}",
                new RationalNumber(BigInteger.TWO, BigInteger.ONE),
                "One plus one equals two."
        );

        Candidate first = new Candidate(FIRST_CANDIDATE_ID, validOutput);
        Candidate second = new Candidate(new CandidateId(TRIAL_ID, 2), validOutput);

        assertNotEquals(first, second);
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(NullPointerException.class,
                () -> new Candidate(null, INVALID_OUTPUT));
    }

    @Test
    void shouldRejectNullOutcome() {
        assertThrows(NullPointerException.class,
                () -> new Candidate(FIRST_CANDIDATE_ID, null));
    }
}