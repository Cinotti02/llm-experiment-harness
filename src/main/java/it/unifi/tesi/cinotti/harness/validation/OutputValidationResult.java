package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;
import java.util.Optional;

public sealed interface OutputValidationResult<T>
        permits OutputValidationResult.Success, OutputValidationResult.DeserializationFailure,
                OutputValidationResult.ContentFailure {

    record Success<T>(String rawOutput, T value) implements OutputValidationResult<T> {

        public Success {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(value, "Validated value must not be null");
        }
    }

    record DeserializationFailure<T>(Optional<String> rawOutput, DeserializationError error)
            implements OutputValidationResult<T> {

        public DeserializationFailure {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(error, "Deserialization error must not be null");
        }
    }

    record ContentFailure<T>(String rawOutput, ContentValidationError error)
            implements OutputValidationResult<T> {

        public ContentFailure {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(error, "Content validation error must not be null");
        }
    }
}
