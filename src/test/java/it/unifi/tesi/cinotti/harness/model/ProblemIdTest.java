package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemIdTest {

    @Test
    void shouldAcceptZeroAsSourceIndex() {
        ProblemId id = new ProblemId(DatasetSplit.TRAIN, 0);

        assertEquals(0, id.sourceIndex());
    }

    @Test
    void shouldDistinguishTheSameIndexAcrossSplits() {
        ProblemId trainId = new ProblemId(DatasetSplit.TRAIN, 0);
        ProblemId testId = new ProblemId(DatasetSplit.TEST, 0);

        assertNotEquals(trainId, testId);
    }

    @Test
    void shouldRejectNegativeSourceIndex() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ProblemId(DatasetSplit.TRAIN, -1)
        );
    }

    @Test
    void shouldRejectNullSplit() {
        assertThrows(
                NullPointerException.class,
                () -> new ProblemId(null, 0)
        );
    }
}