package it.unifi.tesi.cinotti.harness.model;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CandidateOutcomeTest {

    private static final String EXPLANATION = " Twelve. ";

    private static final String RAW_OUTPUT =
            " {\"answer\":\"24/2\",\"explanation\":\" Twelve. \"}\n";

    private static final RationalNumber ANSWER =
            new RationalNumber(BigInteger.valueOf(12), BigInteger.ONE);

    @Test
    void shouldPreserveTheDataOfAValidOutput() {
        CandidateOutcome.Valid outcome =
                new CandidateOutcome.Valid(RAW_OUTPUT, ANSWER, EXPLANATION);

        assertEquals(RAW_OUTPUT, outcome.rawOutput());
        assertEquals(ANSWER, outcome.answer());
        assertEquals(EXPLANATION, outcome.explanation());
    }

    @Test
    void shouldRejectMissingDataInAValidOutput() {
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.Valid(null, ANSWER, EXPLANATION));
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.Valid(RAW_OUTPUT, null, EXPLANATION));
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.Valid(RAW_OUTPUT, ANSWER, null));
    }

    @Test
    void shouldRejectBlankTextInAValidOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> new CandidateOutcome.Valid("", ANSWER, EXPLANATION));
        assertThrows(IllegalArgumentException.class,
                () -> new CandidateOutcome.Valid(RAW_OUTPUT, ANSWER, " \t"));
    }

    @Test
    void shouldPreserveAnEmptyOutputRejectedDuringParsing() {
        CandidateOutcome.InvalidOutput outcome = new CandidateOutcome.InvalidOutput(
                "",
                CandidateOutcome.ValidationStage.PARSING
        );

        assertEquals("", outcome.rawOutput());
        assertEquals(CandidateOutcome.ValidationStage.PARSING, outcome.stage());
    }

    @Test
    void shouldRejectMissingDataInAnInvalidOutput() {
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.InvalidOutput(
                        null, CandidateOutcome.ValidationStage.PARSING));
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.InvalidOutput(RAW_OUTPUT, null));
    }

    @Test
    void shouldPreserveTheTechnicalFailureReason() {
        String reason = "Connection timed out after the final attempt";
        CandidateOutcome.TechnicalFailure outcome =
                new CandidateOutcome.TechnicalFailure(reason);

        assertEquals(reason, outcome.reason());
    }

    @Test
    void shouldRejectAMissingOrBlankTechnicalFailureReason() {
        assertThrows(NullPointerException.class,
                () -> new CandidateOutcome.TechnicalFailure(null));
        assertThrows(IllegalArgumentException.class,
                () -> new CandidateOutcome.TechnicalFailure(" \t"));
    }
}