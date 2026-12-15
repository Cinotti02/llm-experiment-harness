package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatedJudgeOutputTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);

    private static final CandidateId CANDIDATE_ID = new CandidateId(TRIAL_ID, 4);
    private static final String JUSTIFICATION = "  The reasoning is consistent.\nThe answer follows.\t ";

    @Test
    void shouldPreserveTheCandidateIdAndOriginalJustification() {
        ValidatedJudgeOutput output = new ValidatedJudgeOutput(CANDIDATE_ID, JUSTIFICATION);

        assertEquals(CANDIDATE_ID, output.candidateId());
        assertEquals(JUSTIFICATION, output.justification());
    }

    @Test
    void shouldRejectNullCandidateId() {
        assertThrows(NullPointerException.class,
                () -> new ValidatedJudgeOutput(null, JUSTIFICATION));
    }

    @Test
    void shouldRejectNullJustification() {
        assertThrows(NullPointerException.class,
                () -> new ValidatedJudgeOutput(CANDIDATE_ID, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t\r\n", "\u2003"})
    void shouldRejectBlankJustification(String justification) {
        assertThrows(IllegalArgumentException.class,
                () -> new ValidatedJudgeOutput(CANDIDATE_ID, justification));
    }
}
