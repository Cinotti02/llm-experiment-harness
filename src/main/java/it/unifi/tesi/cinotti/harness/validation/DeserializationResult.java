package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;
import java.util.Optional;

public sealed interface DeserializationResult<T>
        permits DeserializationResult.Success, DeserializationResult.Failure {

    record Success<T>(String rawOutput, T value) implements DeserializationResult<T> {

        public Success {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(value, "Deserialized value must not be null");
        }
    }

    record Failure<T>(Optional<String> rawOutput, DeserializationError error)
            implements DeserializationResult<T> {

        public Failure {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(error, "Deserialization error must not be null");
        }
    }
}