package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeserializationResultTest {

    private static final String RAW_OUTPUT = " \t{\"answer\":\"12\"}\r\n";
    private static final String DESERIALIZED_VALUE = "12";

    private static final DeserializationError EMPTY_INPUT_ERROR =
            new DeserializationError(Code.EMPTY_INPUT, Optional.empty());

    @Test
    void shouldPreserveTheRawOutputAndDeserializedValueOnSuccess() {
        DeserializationResult.Success<String> result =
                new DeserializationResult.Success<>(RAW_OUTPUT, DESERIALIZED_VALUE);

        assertEquals(RAW_OUTPUT, result.rawOutput());
        assertEquals(DESERIALIZED_VALUE, result.value());
    }

    @Test
    void shouldPreserveMalformedOutputAndItsErrorOnFailure() {
        Optional<String> malformedOutput = Optional.of(" \t{\"answer\":\r\n");
        DeserializationError error =
                new DeserializationError(Code.INVALID_JSON, Optional.empty());

        DeserializationResult.Failure<String> result =
                new DeserializationResult.Failure<>(malformedOutput, error);

        assertEquals(malformedOutput, result.rawOutput());
        assertEquals(error, result.error());
    }

    @Test
    void shouldDistinguishAbsentOutputFromAnEmptyString() {
        DeserializationResult.Failure<String> absentOutput =
                new DeserializationResult.Failure<>(Optional.empty(), EMPTY_INPUT_ERROR);
        DeserializationResult.Failure<String> emptyOutput =
                new DeserializationResult.Failure<>(Optional.of(""), EMPTY_INPUT_ERROR);

        assertEquals(Optional.empty(), absentOutput.rawOutput());
        assertEquals(Optional.of(""), emptyOutput.rawOutput());
        assertNotEquals(absentOutput, emptyOutput);
    }

    @Test
    void shouldRejectNullSuccessComponents() {
        assertThrows(NullPointerException.class,
                () -> new DeserializationResult.Success<>(null, DESERIALIZED_VALUE));
        assertThrows(NullPointerException.class,
                () -> new DeserializationResult.Success<>(RAW_OUTPUT, null));
    }

    @Test
    void shouldRejectNullFailureComponents() {
        assertThrows(NullPointerException.class,
                () -> new DeserializationResult.Failure<>(null, EMPTY_INPUT_ERROR));
        assertThrows(NullPointerException.class,
                () -> new DeserializationResult.Failure<>(Optional.empty(), null));
    }
}