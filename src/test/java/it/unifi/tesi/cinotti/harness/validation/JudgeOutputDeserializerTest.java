package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JudgeOutputDeserializerTest {

    private static final String SELECTED_ID_FIELD = "selected_id";
    private static final String JUSTIFICATION_FIELD = "justification";

    @Test
    void shouldPreserveTheRawOutputAndDecodeBothFields() {
        String rawOutput =
                " \t{\"justification\":\" Line one.\\nLine two. \",\"selected_id\":\"A\"}\r\n";
        JudgeOutput expected = new JudgeOutput("A", " Line one.\nLine two. ");

        assertEquals(
                new DeserializationResult.Success<>(rawOutput, expected),
                JudgeOutputDeserializer.deserialize(rawOutput)
        );
    }

    @Test
    void shouldPreserveStringsThatStillNeedContentValidation() {
        String rawOutput = "{\"selected_id\":\" A \",\"justification\":\" \\t\"}";
        JudgeOutput expected = new JudgeOutput(" A ", " \t");

        assertEquals(
                new DeserializationResult.Success<>(rawOutput, expected),
                JudgeOutputDeserializer.deserialize(rawOutput)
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
                new DeserializationResult.Failure<>(Optional.of(rawOutput), error),
                JudgeOutputDeserializer.deserialize(rawOutput)
        );
    }

    private static Stream<Arguments> rejectedOutputs() {
        return Stream.of(
                Arguments.of("{\"selected_id\":\"A\",\"selected_id\":\"B\"}",
                        Code.DUPLICATE_KEY, null),
                Arguments.of("{\"selectedId\":\"A\",\"justification\":\"Text\"}",
                        Code.MISSING_FIELD, SELECTED_ID_FIELD),
                Arguments.of("{\"selected_id\":\"A\",\"justification\":\"Text\",\"answer\":\"12/1\"}",
                        Code.UNKNOWN_FIELD, "answer"),
                Arguments.of("{\"selected_id\":1,\"justification\":null}",
                        Code.NULL_FIELD, JUSTIFICATION_FIELD),
                Arguments.of("{\"justification\":false,\"selected_id\":1}",
                        Code.WRONG_FIELD_TYPE, SELECTED_ID_FIELD)
        );
    }
}
