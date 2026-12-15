package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.NormalizationResult;
import it.unifi.tesi.cinotti.harness.normalization.NumericNormalizer;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;

import java.util.Objects;
import java.util.Optional;

public final class SolverOutputValidator {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";

    private SolverOutputValidator() {
    }

    public static ContentValidationResult<ValidatedSolverOutput> validate(SolverOutput output) {
        Objects.requireNonNull(output, "Solver output must not be null");

        return switch (NumericNormalizer.normalize(output.answer())) {
            case NormalizationResult.Failure failure ->
                    new ContentValidationResult.Failure<>(new ContentValidationError(
                            Code.INVALID_NUMERIC_ANSWER, ANSWER_FIELD, Optional.of(failure.error())
                    ));
            case NormalizationResult.Success success -> {
                if (output.explanation().isBlank()) {
                    yield new ContentValidationResult.Failure<>(new ContentValidationError(
                            Code.BLANK_TEXT, EXPLANATION_FIELD, Optional.empty()
                    ));
                }

                yield new ContentValidationResult.Success<>(
                        new ValidatedSolverOutput(success.value(), output.explanation())
                );
            }
        };
    }
}
