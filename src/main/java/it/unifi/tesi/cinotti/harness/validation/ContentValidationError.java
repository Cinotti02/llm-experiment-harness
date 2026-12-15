package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.NormalizationError;

import java.util.Objects;
import java.util.Optional;

/**
 * Rappresenta la prima causa di rifiuto semantico secondo l'ordine del
 * contratto. Il Solver verifica answer e poi explanation. Il Judge verifica
 * selected_id e poi justification. Nell'analisi sperimentale, il codice
 * registrato indica la prima violazione rilevata e l'output può contenerne altre.
 */
public record ContentValidationError(
        Code code,
        String fieldName,
        Optional<NormalizationError> normalizationError
) {

    private static final String ANSWER_FIELD = "answer";
    private static final String EXPLANATION_FIELD = "explanation";
    private static final String SELECTED_ID_FIELD = "selected_id";
    private static final String JUSTIFICATION_FIELD = "justification";

    public ContentValidationError {
        Objects.requireNonNull(code, "Error code must not be null");
        Objects.requireNonNull(fieldName, "Field name must not be null");
        Objects.requireNonNull(normalizationError, "Normalization error must not be null");

        boolean compatibleField = switch (code) {
            case INVALID_NUMERIC_ANSWER -> ANSWER_FIELD.equals(fieldName);
            case BLANK_TEXT -> EXPLANATION_FIELD.equals(fieldName)
                    || JUSTIFICATION_FIELD.equals(fieldName);
            case UNKNOWN_CANDIDATE_ID -> SELECTED_ID_FIELD.equals(fieldName);
        };

        if (!compatibleField) {
            throw new IllegalArgumentException("Invalid field for error code " + code);
        }

        boolean requiresNormalizationError = code == Code.INVALID_NUMERIC_ANSWER;

        if (normalizationError.isPresent() != requiresNormalizationError) {
            throw new IllegalArgumentException("Invalid normalization error for error code " + code);
        }
    }

    public enum Code {
        INVALID_NUMERIC_ANSWER,
        BLANK_TEXT,
        UNKNOWN_CANDIDATE_ID
    }
}
