package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.JudgePresentation;

import java.util.Objects;
import java.util.function.Function;

public final class OutputValidator {

    private OutputValidator() {
    }

    public static OutputValidationResult<ValidatedSolverOutput> validateSolver(String rawOutput) {
        return validateContent(
                SolverOutputDeserializer.deserialize(rawOutput),
                SolverOutputValidator::validate
        );
    }

    public static OutputValidationResult<ValidatedJudgeOutput> validateJudge(
            String rawOutput, JudgePresentation presentation
    ) {
        Objects.requireNonNull(presentation, "Judge presentation must not be null");

        return validateContent(
                JudgeOutputDeserializer.deserialize(rawOutput),
                output -> JudgeOutputValidator.validate(output, presentation)
        );
    }

    private static <T, R> OutputValidationResult<R> validateContent(
            DeserializationResult<T> deserialized,
            Function<T, ContentValidationResult<R>> validator
    ) {
        return switch (deserialized) {
            case DeserializationResult.Failure<T> failure ->
                    new OutputValidationResult.DeserializationFailure<>(failure.rawOutput(), failure.error());
            case DeserializationResult.Success<T> parsed -> {
                yield switch (validator.apply(parsed.value())) {
                    case ContentValidationResult.Success<R> success ->
                            new OutputValidationResult.Success<>(parsed.rawOutput(), success.value());
                    case ContentValidationResult.Failure<R> failure ->
                            new OutputValidationResult.ContentFailure<>(parsed.rawOutput(), failure.error());
                };
            }
        };
    }
}
