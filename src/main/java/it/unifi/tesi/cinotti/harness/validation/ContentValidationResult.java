package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;

public sealed interface ContentValidationResult<T>
        permits ContentValidationResult.Success, ContentValidationResult.Failure {

    record Success<T>(T value) implements ContentValidationResult<T> {

        public Success {
            Objects.requireNonNull(value, "Validated value must not be null");
        }
    }

    record Failure<T>(ContentValidationError error) implements ContentValidationResult<T> {

        public Failure {
            Objects.requireNonNull(error, "Content validation error must not be null");
        }
    }
}
