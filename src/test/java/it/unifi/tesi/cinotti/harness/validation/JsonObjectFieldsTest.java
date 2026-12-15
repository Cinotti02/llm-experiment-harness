package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonObjectFieldsTest {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";
    private static final List<String> REQUIRED_FIELDS =
            List.of(ANSWER_FIELD, EXPLANATION_FIELD);

    @ParameterizedTest
    @MethodSource("structuralViolations")
    void shouldReportTheFirstErrorByCategoryAndFieldOrder(
            String rawOutput, Code expectedCode, String expectedField
    ) {
        Optional<DeserializationError> error = JsonObjectFields.validate(
                StrictJsonParser.parseObject(rawOutput),
                REQUIRED_FIELDS
        );

        assertEquals(
                Optional.of(new DeserializationError(expectedCode, Optional.of(expectedField))),
                error
        );
    }

    private static Stream<Arguments> structuralViolations() {
        return Stream.of(
                Arguments.of("{\"answer\":12,\"extra\":null}",
                        Code.MISSING_FIELD, EXPLANATION_FIELD),
                Arguments.of("{}", Code.MISSING_FIELD, ANSWER_FIELD),
                Arguments.of("{\"answer\":null,\"explanation\":false,\"z\":0,\"a\":0}",
                        Code.UNKNOWN_FIELD, "z"),
                Arguments.of("{\"answer\":\"12\",\"explanation\":\"Text\",\"\":0}",
                        Code.UNKNOWN_FIELD, ""),
                Arguments.of("{\"answer\":12,\"explanation\":null}",
                        Code.NULL_FIELD, EXPLANATION_FIELD),
                Arguments.of("{\"explanation\":null,\"answer\":null}",
                        Code.NULL_FIELD, ANSWER_FIELD),
                Arguments.of("{\"explanation\":false,\"answer\":12}",
                        Code.WRONG_FIELD_TYPE, ANSWER_FIELD)
        );
    }

    @Test
    void shouldAcceptStringsThatStillNeedContentValidation() {
        Optional<DeserializationError> error = JsonObjectFields.validate(
                StrictJsonParser.parseObject("{\"explanation\":\" \",\"answer\":\"12 kg\"}"),
                REQUIRED_FIELDS
        );

        assertTrue(error.isEmpty());
    }
}