package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.NormalizationError;
import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigInteger;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolverOutputValidatorTest {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";
    private static final String VALID_ANSWER = "24/2";
    private static final String VALID_EXPLANATION = "  Divide 24 by 2.\nThe result is 12.\t ";
    private static final String BLANK_EXPLANATION = " \t\r\n";

    @Test
    void shouldNormalizeTheAnswerAndPreserveTheExplanation() {
        SolverOutput output = new SolverOutput(VALID_ANSWER, VALID_EXPLANATION);
        RationalNumber expectedAnswer = new RationalNumber(BigInteger.valueOf(12), BigInteger.ONE);

        assertEquals(
                new ContentValidationResult.Success<>(
                        new ValidatedSolverOutput(expectedAnswer, VALID_EXPLANATION)
                ),
                SolverOutputValidator.validate(output)
        );
    }

    @Test
    void shouldRejectBlankExplanationAfterAcceptingTheAnswer() {
        SolverOutput output = new SolverOutput(VALID_ANSWER, BLANK_EXPLANATION);
        ContentValidationError expectedError =
                new ContentValidationError(Code.BLANK_TEXT, EXPLANATION_FIELD, Optional.empty());

        assertEquals(
                new ContentValidationResult.Failure<>(expectedError),
                SolverOutputValidator.validate(output)
        );
    }

    @Test
    void shouldReportTheAnswerErrorWhenBothFieldsViolateTheContract() {
        SolverOutput output = new SolverOutput("12/0", BLANK_EXPLANATION);
        ContentValidationError expectedError = new ContentValidationError(
                Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, Optional.of(NormalizationError.ZERO_DENOMINATOR)
        );

        assertEquals(
                new ContentValidationResult.Failure<>(expectedError),
                SolverOutputValidator.validate(output)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAnswers")
    void shouldPreserveTheNormalizationCause(String answer, NormalizationError cause) {
        SolverOutput output = new SolverOutput(answer, VALID_EXPLANATION);
        ContentValidationError expectedError =
                new ContentValidationError(Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, Optional.of(cause));

        assertEquals(
                new ContentValidationResult.Failure<>(expectedError),
                SolverOutputValidator.validate(output)
        );
    }

    private static Stream<Arguments> invalidAnswers() {
        return Stream.of(
                Arguments.of("", NormalizationError.EMPTY_INPUT),
                Arguments.of("12 kg", NormalizationError.INVALID_FORMAT)
        );
    }

    @Test
    void shouldRejectNullSolverOutput() {
        assertThrows(NullPointerException.class, () -> SolverOutputValidator.validate(null));
    }
}
