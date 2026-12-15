package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonOutputDeserializerTest {

    private static final String FIELD = "value";
    private static final List<String> REQUIRED_FIELDS = List.of(FIELD);
    private static final String VALID_OUTPUT = " {\"value\":\"text\"}\n";

    @Test
    void shouldCreateTheValueAndPreserveTheRawOutput() {
        DeserializationResult<String> result = JsonOutputDeserializer.deserialize(
                VALID_OUTPUT, REQUIRED_FIELDS, object -> object.get(FIELD).stringValue()
        );

        assertEquals(new DeserializationResult.Success<>(VALID_OUTPUT, "text"), result);
    }

    @Test
    void shouldReportParserErrorsBeforeStructuralErrors() {
        String rawOutput = "{} {}";
        DeserializationError error =
                new DeserializationError(Code.TRAILING_TOKEN, Optional.empty());

        DeserializationResult<String> result = JsonOutputDeserializer.deserialize(
                rawOutput, REQUIRED_FIELDS, object -> {
                    throw new AssertionError("Value construction must be skipped");
                }
        );

        assertEquals(new DeserializationResult.Failure<>(Optional.of(rawOutput), error), result);
    }

    @Test
    void shouldSkipValueConstructionOnStructuralFailure() {
        String rawOutput = "{\"value\":null}";
        DeserializationError error =
                new DeserializationError(Code.NULL_FIELD, Optional.of(FIELD));

        DeserializationResult<String> result = JsonOutputDeserializer.deserialize(
                rawOutput, REQUIRED_FIELDS, object -> {
                    throw new AssertionError("Value construction must be skipped");
                }
        );

        assertEquals(new DeserializationResult.Failure<>(Optional.of(rawOutput), error), result);
    }

    @Test
    void shouldPropagateInternalValueConstructionFailures() {
        IllegalStateException internalError = new IllegalStateException("Internal test failure");

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> JsonOutputDeserializer.deserialize(VALID_OUTPUT, REQUIRED_FIELDS, object -> {
                    throw internalError;
                })
        );

        assertEquals(internalError, thrown);
    }
}