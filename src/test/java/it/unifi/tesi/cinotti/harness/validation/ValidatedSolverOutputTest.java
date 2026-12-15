package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatedSolverOutputTest {

    private static final RationalNumber ANSWER =
            new RationalNumber(BigInteger.valueOf(3), BigInteger.TWO);
    private static final String EXPLANATION = "  Divide three by two.\nThe result is 1.5.\t ";

    @Test
    void shouldPreserveTheRationalAnswerAndOriginalExplanation() {
        ValidatedSolverOutput output = new ValidatedSolverOutput(ANSWER, EXPLANATION);

        assertEquals(ANSWER, output.answer());
        assertEquals(EXPLANATION, output.explanation());
    }

    @Test
    void shouldRejectNullAnswer() {
        assertThrows(NullPointerException.class,
                () -> new ValidatedSolverOutput(null, EXPLANATION));
    }

    @Test
    void shouldRejectNullExplanation() {
        assertThrows(NullPointerException.class,
                () -> new ValidatedSolverOutput(ANSWER, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t\r\n", "\u2003"})
    void shouldRejectBlankExplanation(String explanation) {
        assertThrows(IllegalArgumentException.class,
                () -> new ValidatedSolverOutput(ANSWER, explanation));
    }
}
