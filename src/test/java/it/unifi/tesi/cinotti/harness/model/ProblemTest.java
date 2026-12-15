package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemTest {

    private static final ProblemId PROBLEM_ID =
            new ProblemId(DatasetSplit.TRAIN, 0);

    private static final String ORIGINAL_QUESTION =
            "  Mia has 8 apples.\nShe gives away 3. How many are left?\t";

    @Test
    void shouldPreserveIdAndOriginalQuestion() {
        Problem problem = new Problem(PROBLEM_ID, ORIGINAL_QUESTION);

        assertEquals(PROBLEM_ID, problem.id());
        assertEquals(ORIGINAL_QUESTION, problem.question());
    }

    @Test
    void shouldRejectNullId() {
        assertThrows(
                NullPointerException.class,
                () -> new Problem(null, ORIGINAL_QUESTION)
        );
    }

    @Test
    void shouldRejectNullQuestion() {
        assertThrows(
                NullPointerException.class,
                () -> new Problem(PROBLEM_ID, null)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t\n"})
    void shouldRejectBlankQuestion(String question) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Problem(PROBLEM_ID, question)
        );
    }
}