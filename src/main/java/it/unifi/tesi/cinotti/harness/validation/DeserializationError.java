package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;
import java.util.Optional;

public record DeserializationError(Code code, Optional<String> fieldName) {

    public DeserializationError {
        Objects.requireNonNull(code, "Error code must not be null");
        Objects.requireNonNull(fieldName, "Field name must not be null");

        switch (code) {
            case MISSING_FIELD, UNKNOWN_FIELD, NULL_FIELD, WRONG_FIELD_TYPE -> {
                if (fieldName.isEmpty()) {
                    throw new IllegalArgumentException("Error code requires a field name");
                }
            }
            case EMPTY_INPUT, INVALID_JSON, TRAILING_TOKEN, EXPECTED_OBJECT -> {
                if (fieldName.isPresent()) {
                    throw new IllegalArgumentException("Error code does not identify a field");
                }
            }
            case DUPLICATE_KEY -> {
                // Il parser può rilevare il duplicato senza riportare il nome.
            }
        }
    }

    public Phase phase() {
        return code.phase;
    }

    public enum Phase {
        PARSING,
        STRUCTURE
    }

    public enum Code {
        EMPTY_INPUT(Phase.PARSING),
        INVALID_JSON(Phase.PARSING),
        TRAILING_TOKEN(Phase.PARSING),
        EXPECTED_OBJECT(Phase.STRUCTURE),
        DUPLICATE_KEY(Phase.STRUCTURE),
        MISSING_FIELD(Phase.STRUCTURE),
        UNKNOWN_FIELD(Phase.STRUCTURE),
        NULL_FIELD(Phase.STRUCTURE),
        WRONG_FIELD_TYPE(Phase.STRUCTURE);

        private final Phase phase;

        Code(Phase phase) {
            this.phase = phase;
        }
    }
}