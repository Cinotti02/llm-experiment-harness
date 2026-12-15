package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.JudgePresentation;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;

import java.util.Objects;
import java.util.Optional;

public final class JudgeOutputValidator {

    private static final String SELECTED_ID_FIELD = "selected_id";
    private static final String JUSTIFICATION_FIELD = "justification";

    private JudgeOutputValidator() {
    }

    public static ContentValidationResult<ValidatedJudgeOutput> validate(
            JudgeOutput output, JudgePresentation presentation
    ) {
        Objects.requireNonNull(output, "Judge output must not be null");
        Objects.requireNonNull(presentation, "Judge presentation must not be null");

        Optional<CandidateId> candidateId = presentation.entries().stream()
                .filter(entry -> entry.neutralId().equals(output.selectedId()))
                .map(JudgePresentation.Entry::candidateId)
                .findFirst();

        if (candidateId.isEmpty()) {
            return new ContentValidationResult.Failure<>(new ContentValidationError(
                    Code.UNKNOWN_CANDIDATE_ID, SELECTED_ID_FIELD, Optional.empty()
            ));
        }

        if (output.justification().isBlank()) {
            return new ContentValidationResult.Failure<>(new ContentValidationError(
                    Code.BLANK_TEXT, JUSTIFICATION_FIELD, Optional.empty()
            ));
        }

        return new ContentValidationResult.Success<>(
                new ValidatedJudgeOutput(candidateId.get(), output.justification())
        );
    }
}
