package it.unifi.tesi.cinotti.harness.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolverOutputTest {

    private static final String ANSWER = " 24/2 ";
    private static final String EXPLANATION = " Divide 24 by 2.\n";

    @Test
    void shouldPreserveTheDecodedStringsExactly() {
        SolverOutput output = new SolverOutput(ANSWER, EXPLANATION);

        assertEquals(ANSWER, output.answer());
        assertEquals(EXPLANATION, output.explanation());
    }

    @Test
    void shouldAllowStringsThatRequireContentValidation() {
        String answer = "12 kg";
        String explanation = " \t";

        SolverOutput output = new SolverOutput(answer, explanation);

        assertEquals(answer, output.answer());
        assertEquals(explanation, output.explanation());
    }

    @Test
    void shouldRejectNullAnswer() {
        assertThrows(NullPointerException.class,
                () -> new SolverOutput(null, EXPLANATION));
    }

    @Test
    void shouldRejectNullExplanation() {
        assertThrows(NullPointerException.class,
                () -> new SolverOutput(ANSWER, null));
    }
}