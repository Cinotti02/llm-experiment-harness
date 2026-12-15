package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.normalization.NormalizationError;
import it.unifi.tesi.cinotti.harness.validation.ContentValidationError.Code;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContentValidationResultTest {

    @Test
    void shouldPreserveTheValidatedValue() {
        String validatedValue = "Valid content";
        ContentValidationResult.Success<String> result =
                new ContentValidationResult.Success<>(validatedValue);

        assertEquals(validatedValue, result.value());
    }

    @Test
    void shouldPreserveTheErrorAndItsNormalizationCause() {
        ContentValidationError error = new ContentValidationError(
                Code.INVALID_NUMERIC_ANSWER,
                "answer",
                Optional.of(NormalizationError.ZERO_DENOMINATOR)
        );
        ContentValidationResult.Failure<String> result =
                new ContentValidationResult.Failure<>(error);

        assertEquals(error, result.error());
    }

    @Test
    void shouldRejectNullSuccessValue() {
        assertThrows(NullPointerException.class,
                () -> new ContentValidationResult.Success<>(null));
    }

    @Test
    void shouldRejectNullFailureError() {
        assertThrows(NullPointerException.class,
                () -> new ContentValidationResult.Failure<>(null));
    }
}
