package it.unifi.tesi.cinotti.harness.model;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemReferenceTest {

    private static final ProblemId PROBLEM_ID =
            new ProblemId(DatasetSplit.TRAIN, 0);

    private static final RationalNumber ANSWER =
            new RationalNumber(BigInteger.valueOf(3), BigInteger.TWO);

    @Test
    void shouldPreserveIdAndReferenceAnswer() {
        ProblemReference reference = new ProblemReference(PROBLEM_ID, ANSWER);

        assertEquals(PROBLEM_ID, reference.id());
        assertEquals(ANSWER, reference.answer());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(
                NullPointerException.class,
                () -> new ProblemReference(null, ANSWER)
        );
    }

    @Test
    void shouldRejectNullAnswer() {
        assertThrows(
                NullPointerException.class,
                () -> new ProblemReference(PROBLEM_ID, null)
        );
    }
}