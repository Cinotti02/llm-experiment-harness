package it.unifi.tesi.cinotti.harness.model;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatasetSplitTest {

    @Test
    void shouldContainOnlyTrainAndTest() {
        assertEquals(
                EnumSet.of(DatasetSplit.TRAIN, DatasetSplit.TEST),
                EnumSet.allOf(DatasetSplit.class)
        );
    }
}