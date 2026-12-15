package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Code;
import it.unifi.tesi.cinotti.harness.validation.DeserializationError.Phase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeserializationErrorTest {

    private static final Optional<String> ANSWER_FIELD = Optional.of("answer");
    private static final Optional<String> NO_FIELD = Optional.empty();

    @ParameterizedTest
    @MethodSource("errorCodes")
    void shouldClassifyEachCodeAndEnforceItsFieldNamePolicy(
            Code code, Phase phase, FieldNamePolicy fieldNamePolicy
    ) {
        switch (fieldNamePolicy) {
            case REQUIRED -> {
                assertValidError(code, phase, ANSWER_FIELD);
                assertThrows(IllegalArgumentException.class,
                        () -> new DeserializationError(code, NO_FIELD));
            }
            case FORBIDDEN -> {
                assertValidError(code, phase, NO_FIELD);
                assertThrows(IllegalArgumentException.class,
                        () -> new DeserializationError(code, ANSWER_FIELD));
            }
            case OPTIONAL -> {
                assertValidError(code, phase, NO_FIELD);
                assertValidError(code, phase, ANSWER_FIELD);
            }
        }
    }

    private static Stream<Arguments> errorCodes() {
        return Stream.of(
                Arguments.of(Code.EMPTY_INPUT, Phase.PARSING, FieldNamePolicy.FORBIDDEN),
                Arguments.of(Code.INVALID_JSON, Phase.PARSING, FieldNamePolicy.FORBIDDEN),
                Arguments.of(Code.TRAILING_TOKEN, Phase.PARSING, FieldNamePolicy.FORBIDDEN),
                Arguments.of(Code.EXPECTED_OBJECT, Phase.STRUCTURE, FieldNamePolicy.FORBIDDEN),
                Arguments.of(Code.DUPLICATE_KEY, Phase.STRUCTURE, FieldNamePolicy.OPTIONAL),
                Arguments.of(Code.MISSING_FIELD, Phase.STRUCTURE, FieldNamePolicy.REQUIRED),
                Arguments.of(Code.UNKNOWN_FIELD, Phase.STRUCTURE, FieldNamePolicy.REQUIRED),
                Arguments.of(Code.NULL_FIELD, Phase.STRUCTURE, FieldNamePolicy.REQUIRED),
                Arguments.of(Code.WRONG_FIELD_TYPE, Phase.STRUCTURE, FieldNamePolicy.REQUIRED)
        );
    }

    @Test
    void shouldPreserveAnEmptyJsonFieldName() {
        assertValidError(Code.UNKNOWN_FIELD, Phase.STRUCTURE, Optional.of(""));
    }

    @Test
    void shouldRejectNullComponents() {
        assertThrows(NullPointerException.class,
                () -> new DeserializationError(null, NO_FIELD));
        assertThrows(NullPointerException.class,
                () -> new DeserializationError(Code.INVALID_JSON, null));
    }

    private static void assertValidError(Code code, Phase phase, Optional<String> fieldName) {
        DeserializationError error = new DeserializationError(code, fieldName);

        assertEquals(code, error.code());
        assertEquals(phase, error.phase());
        assertEquals(fieldName, error.fieldName());
    }

    private enum FieldNamePolicy {
        REQUIRED,
        FORBIDDEN,
        OPTIONAL
    }
}