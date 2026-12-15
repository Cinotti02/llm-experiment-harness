package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.JudgePresentation;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.normalization.NormalizationError;
import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OutputValidatorTest {

    private static final TrialId TRIAL_ID =
            new TrialId("pilot-01", new ProblemId(DatasetSplit.TRAIN, 0), 1);
    private static final CandidateId CANDIDATE_ID = new CandidateId(TRIAL_ID, 4);
    private static final JudgePresentation PRESENTATION = new JudgePresentation(
            TRIAL_ID, List.of(new JudgePresentation.Entry("A", CANDIDATE_ID))
    );

    @ParameterizedTest
    @ValueSource(strings = {"12", "12.0", "24/2"})
    void shouldPreserveSolverRawOutputAndReturnTheNormalizedAnswer(String declaredAnswer) {
        String rawOutput =
                " \t{\"answer\":\"" + declaredAnswer + "\",\"explanation\":\" Equivalent value.\\n\"}\r\n";
        RationalNumber answer = new RationalNumber(BigInteger.valueOf(12), BigInteger.ONE);
        ValidatedSolverOutput value = new ValidatedSolverOutput(answer, " Equivalent value.\n");

        assertEquals(new OutputValidationResult.Success<>(rawOutput, value),
                OutputValidator.validateSolver(rawOutput));
    }

    @Test
    void shouldPreserveJudgeRawOutputAndResolveTheSelectedCandidate() {
        String rawOutput = " \t{\"selected_id\":\"A\",\"justification\":\" Reasoned selection.\\n\"}\r\n";
        ValidatedJudgeOutput value = new ValidatedJudgeOutput(CANDIDATE_ID, " Reasoned selection.\n");

        assertEquals(new OutputValidationResult.Success<>(rawOutput, value),
                OutputValidator.validateJudge(rawOutput, PRESENTATION));
    }

    @Test
    void shouldPreserveRawOutputAndTheNumericFailureCause() {
        String rawOutput = " {\"answer\":\"12/0\",\"explanation\":\" \"}\r\n";
        ContentValidationError error = new ContentValidationError(
                ContentValidationError.Code.INVALID_NUMERIC_ANSWER,
                "answer",
                Optional.of(NormalizationError.ZERO_DENOMINATOR)
        );

        assertEquals(new OutputValidationResult.ContentFailure<>(rawOutput, error),
                OutputValidator.validateSolver(rawOutput));
    }

    @Test
    void shouldPreserveRawOutputWhenTheJudgeIdDoesNotMatch() {
        String rawOutput = " {\"selected_id\":\" A \",\"justification\":\" \"}\n";
        ContentValidationError error = new ContentValidationError(
                ContentValidationError.Code.UNKNOWN_CANDIDATE_ID, "selected_id", Optional.empty()
        );

        assertEquals(new OutputValidationResult.ContentFailure<>(rawOutput, error),
                OutputValidator.validateJudge(rawOutput, PRESENTATION));
    }

    @Test
    void shouldPreserveTheStructuralErrorAndRawOutput() {
        String rawOutput = " {\"selected_id\":null,\"justification\":\" \"}\n";
        DeserializationError error =
                new DeserializationError(DeserializationError.Code.NULL_FIELD, Optional.of("selected_id"));

        assertEquals(new OutputValidationResult.DeserializationFailure<>(Optional.of(rawOutput), error),
                OutputValidator.validateJudge(rawOutput, PRESENTATION));
    }

    @Test
    void shouldPreserveMalformedSolverOutput() {
        String rawOutput = " \t{\"answer\":";
        DeserializationError error =
                new DeserializationError(DeserializationError.Code.INVALID_JSON, Optional.empty());

        assertEquals(new OutputValidationResult.DeserializationFailure<>(Optional.of(rawOutput), error),
                OutputValidator.validateSolver(rawOutput));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldPreserveTheDifferenceBetweenAbsentAndEmptyOutput(String rawOutput) {
        DeserializationError error =
                new DeserializationError(DeserializationError.Code.EMPTY_INPUT, Optional.empty());

        assertEquals(new OutputValidationResult.DeserializationFailure<>(Optional.ofNullable(rawOutput), error),
                OutputValidator.validateSolver(rawOutput));
    }

    @Test
    void shouldRejectMissingJudgePresentation() {
        assertThrows(NullPointerException.class, () -> OutputValidator.validateJudge("{}", null));
    }
}
