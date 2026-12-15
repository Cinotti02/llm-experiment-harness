package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SolverOutputDeserializerTest {

    @Test
    void shouldPreserveTheRawOutputAndDecodeBothFields() {
        String rawOutput =
                " \t{\"explanation\":\" Line one.\\nLine two. \",\"answer\":\" 24/2 \"}\r\n";

        SolverOutput expected = new SolverOutput(" 24/2 ", " Line one.\nLine two. ");

        assertEquals(
                new DeserializationResult.Success<>(rawOutput, expected),
                SolverOutputDeserializer.deserialize(rawOutput)
        );
    }

    @Test
    void shouldLeaveContentValidationToTheNextStage() {
        String rawOutput = "{\"answer\":\"12 kg\",\"explanation\":\" \\t\"}";
        SolverOutput expected = new SolverOutput("12 kg", " \t");

        assertEquals(
                new DeserializationResult.Success<>(rawOutput, expected),
                SolverOutputDeserializer.deserialize(rawOutput)
        );
    }

    @ParameterizedTest
    @MethodSource("rejectedOutputs")
    void shouldPreserveRejectedOutputAndReportTheExpectedError(
            String rawOutput, Code expectedCode, String expectedField
    ) {
        DeserializationError error = new DeserializationError(
                expectedCode, Optional.ofNullable(expectedField)
        );

        assertEquals(
                new DeserializationResult.Failure<>(Optional.ofNullable(rawOutput), error),
                SolverOutputDeserializer.deserialize(rawOutput)
        );
    }

    private static Stream<Arguments> rejectedOutputs() {
        return Stream.of(
                Arguments.of(null, Code.EMPTY_INPUT, null),
                Arguments.of("", Code.EMPTY_INPUT, null),
                Arguments.of(" \t{\"answer\":", Code.INVALID_JSON, null),
                Arguments.of("{} {}", Code.TRAILING_TOKEN, null),
                Arguments.of("[]", Code.EXPECTED_OBJECT, null),
                Arguments.of("{\"answer\":\"12\",\"answer\":\"24/2\"}",
                        Code.DUPLICATE_KEY, null),
                Arguments.of("{\"answer\":12,\"extra\":null}",
                        Code.MISSING_FIELD, "explanation"),
                Arguments.of("{\"answer\":\"12\",\"explanation\":\"Text\",\"extra\":null}",
                        Code.UNKNOWN_FIELD, "extra"),
                Arguments.of("{\"answer\":12,\"explanation\":null}",
                        Code.NULL_FIELD, "explanation"),
                Arguments.of("{\"answer\":12,\"explanation\":\"Text\"}",
                        Code.WRONG_FIELD_TYPE, "answer")
        );
    }
}