package it.unifi.tesi.cinotti.harness.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JudgeOutputTest {

    private static final String SELECTED_ID = " A ";
    private static final String JUSTIFICATION = " The calculation is correct.\n";

    @Test
    void shouldPreserveTheDecodedStringsExactly() {
        JudgeOutput output = new JudgeOutput(SELECTED_ID, JUSTIFICATION);

        assertEquals(SELECTED_ID, output.selectedId());
        assertEquals(JUSTIFICATION, output.justification());
    }

    @Test
    void shouldAllowStringsThatRequireContentValidation() {
        String selectedId = "";
        String justification = " \t";

        JudgeOutput output = new JudgeOutput(selectedId, justification);

        assertEquals(selectedId, output.selectedId());
        assertEquals(justification, output.justification());
    }

    @Test
    void shouldRejectNullSelectedId() {
        assertThrows(NullPointerException.class,
                () -> new JudgeOutput(null, JUSTIFICATION));
    }

    @Test
    void shouldRejectNullJustification() {
        assertThrows(NullPointerException.class,
                () -> new JudgeOutput(SELECTED_ID, null));
    }
}