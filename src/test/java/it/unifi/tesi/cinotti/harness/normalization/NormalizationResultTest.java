
package it.unifi.tesi.cinotti.harness.normalization;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica gli invarianti degli esiti
 * della normalizzazione numerica.
 */
class NormalizationResultTest {

    @Test
    void shouldRepresentSuccessfulNormalization() {

        RationalNumber value = new RationalNumber(
                BigInteger.valueOf(12),
                BigInteger.ONE
        );

        NormalizationResult.Success result =
                new NormalizationResult.Success(value);

        assertEquals(value, result.value());
        assertTrue(result.isSuccess());
        assertFalse(result.isFailure());
    }

    @Test
    void shouldRepresentFailedNormalization() {

        NormalizationResult.Failure result =
                new NormalizationResult.Failure(
                        NormalizationError.INVALID_FORMAT
                );

        assertEquals(
                NormalizationError.INVALID_FORMAT,
                result.error()
        );

        assertFalse(result.isSuccess());
        assertTrue(result.isFailure());
    }

    @Test
    void shouldRejectNullSuccessValue() {

        assertThrows(
                NullPointerException.class,
                () -> new NormalizationResult.Success(null)
        );
    }

    @Test
    void shouldRejectNullFailureError() {

        assertThrows(
                NullPointerException.class,
                () -> new NormalizationResult.Failure(null)
        );
    }

    @Test
    void shouldConsiderEquivalentSuccessResultsEqual() {

        RationalNumber first = new RationalNumber(
                BigInteger.valueOf(12),
                BigInteger.ONE
        );

        RationalNumber second = new RationalNumber(
                BigInteger.valueOf(24),
                BigInteger.TWO
        );

        assertEquals(
                new NormalizationResult.Success(first),
                new NormalizationResult.Success(second)
        );
    }

    @Test
    void shouldConsiderIdenticalFailureResultsEqual() {

        assertEquals(
                new NormalizationResult.Failure(
                        NormalizationError.INVALID_FORMAT
                ),
                new NormalizationResult.Failure(
                        NormalizationError.INVALID_FORMAT
                )
        );
    }

    @Test
    void shouldDistinguishDifferentFailureResults() {

        assertNotEquals(
                new NormalizationResult.Failure(
                        NormalizationError.INVALID_FORMAT
                ),
                new NormalizationResult.Failure(
                        NormalizationError.ZERO_DENOMINATOR
                )
        );
    }

    @Test
    void shouldDistinguishSuccessFromFailure() {

        NormalizationResult success =
                new NormalizationResult.Success(
                        new RationalNumber(
                                BigInteger.ONE,
                                BigInteger.ONE
                        )
                );

        NormalizationResult failure =
                new NormalizationResult.Failure(
                        NormalizationError.INVALID_FORMAT
                );

        assertNotEquals(success, failure);
    }
}
