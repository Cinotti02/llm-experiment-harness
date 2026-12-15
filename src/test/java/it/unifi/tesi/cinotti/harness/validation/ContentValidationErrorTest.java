package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.NormalizationError;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContentValidationErrorTest {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";
    private static final String SELECTED_ID_FIELD = "selected_id";
    private static final String JUSTIFICATION_FIELD = "justification";
    private static final Optional<NormalizationError> NO_CAUSE = Optional.empty();
    private static final Optional<NormalizationError> NUMERIC_CAUSE =
            Optional.of(NormalizationError.ZERO_DENOMINATOR);

    @ParameterizedTest
    @MethodSource("validCombinations")
    void shouldPreserveValidComponents(
            Code code, String fieldName, Optional<NormalizationError> cause
    ) {
        ContentValidationError error = new ContentValidationError(code, fieldName, cause);

        assertEquals(code, error.code());
        assertEquals(fieldName, error.fieldName());
        assertEquals(cause, error.normalizationError());
    }

    @ParameterizedTest
    @MethodSource("incompatibleCombinations")
    void shouldRejectIncompatibleFieldsOrCauses(
            Code code, String fieldName, Optional<NormalizationError> cause
    ) {
        assertThrows(IllegalArgumentException.class,
                () -> new ContentValidationError(code, fieldName, cause));
    }

    @ParameterizedTest
    @MethodSource("nullComponents")
    void shouldRejectNullComponents(
            Code code, String fieldName, Optional<NormalizationError> cause
    ) {
        assertThrows(NullPointerException.class,
                () -> new ContentValidationError(code, fieldName, cause));
    }

    private static Stream<Arguments> validCombinations() {
        return Stream.of(
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.BLANK_TEXT, EXPLANATION_FIELD, NO_CAUSE),
                Arguments.of(Code.BLANK_TEXT, JUSTIFICATION_FIELD, NO_CAUSE),
                Arguments.of(Code.UNKNOWN_CANDIDATE_ID, SELECTED_ID_FIELD, NO_CAUSE)
        );
    }

    private static Stream<Arguments> incompatibleCombinations() {
        return Stream.of(
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, EXPLANATION_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, JUSTIFICATION_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, SELECTED_ID_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.BLANK_TEXT, ANSWER_FIELD, NO_CAUSE),
                Arguments.of(Code.BLANK_TEXT, SELECTED_ID_FIELD, NO_CAUSE),
                Arguments.of(Code.UNKNOWN_CANDIDATE_ID, ANSWER_FIELD, NO_CAUSE),
                Arguments.of(Code.UNKNOWN_CANDIDATE_ID, EXPLANATION_FIELD, NO_CAUSE),
                Arguments.of(Code.UNKNOWN_CANDIDATE_ID, JUSTIFICATION_FIELD, NO_CAUSE),
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, NO_CAUSE),
                Arguments.of(Code.BLANK_TEXT, EXPLANATION_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.BLANK_TEXT, JUSTIFICATION_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.UNKNOWN_CANDIDATE_ID, SELECTED_ID_FIELD, NUMERIC_CAUSE)
        );
    }

    private static Stream<Arguments> nullComponents() {
        return Stream.of(
                Arguments.of(null, ANSWER_FIELD, NUMERIC_CAUSE),
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, null, NUMERIC_CAUSE),
                Arguments.of(Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, null)
        );
    }
}
