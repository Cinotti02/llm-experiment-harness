
package it.unifi.tesi.cinotti.harness.normalization;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica gli invarianti della rappresentazione
 * canonica dei numeri razionali.
 */
class RationalNumberTest {

    @Test
    void shouldReduceFractionToLowestTerms() {
        RationalNumber number = rational(24, 2);

        assertEquals(BigInteger.valueOf(12), number.numerator());
        assertEquals(BigInteger.ONE, number.denominator());
    }

    @Test
    void shouldPreserveNegativeNumerator() {
        RationalNumber number = rational(-6, 8);

        assertEquals(rational(-3, 4), number);
    }

    @Test
    void shouldNormalizeNegativeDenominator() {
        RationalNumber number = rational(6, -8);

        assertEquals(rational(-3, 4), number);
    }

    @Test
    void shouldNormalizeDoubleNegativeSign() {
        RationalNumber number = rational(-6, -8);

        assertEquals(rational(3, 4), number);
    }

    @Test
    void shouldRepresentZeroCanonically() {
        assertEquals(rational(0, 1), rational(0, 15));
        assertEquals(rational(0, 1), rational(0, -15));
    }

    @Test
    void shouldRejectZeroDenominator() {
        assertThrows(
                IllegalArgumentException.class,
                () -> rational(5, 0)
        );
    }

    @Test
    void shouldRejectZeroDividedByZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> rational(0, 0)
        );
    }

    @Test
    void shouldRejectNullNumerator() {
        assertThrows(
                NullPointerException.class,
                () -> new RationalNumber(null, BigInteger.ONE)
        );
    }

    @Test
    void shouldRejectNullDenominator() {
        assertThrows(
                NullPointerException.class,
                () -> new RationalNumber(BigInteger.ONE, null)
        );
    }

    @Test
    void shouldConsiderEquivalentFractionsEqual() {
        assertEquals(rational(12, 1), rational(24, 2));
        assertEquals(rational(12, 1), rational(120, 10));
    }

    @Test
    void shouldDistinguishDifferentValues() {
        assertNotEquals(rational(12, 1), rational(15, 1));
    }

    @Test
    void shouldProduceEqualHashCodesForEquivalentFractions() {
        assertEquals(
                rational(12, 1).hashCode(),
                rational(24, 2).hashCode()
        );
    }

    @Test
    void shouldSupportArbitraryPrecision() {
        BigInteger numerator =
                new BigInteger("123456789012345678901234567890");

        RationalNumber number = new RationalNumber(
                numerator.multiply(BigInteger.TWO),
                BigInteger.TWO
        );

        assertEquals(numerator, number.numerator());
        assertEquals(BigInteger.ONE, number.denominator());
    }

    @Test
    void shouldReturnCanonicalStringRepresentation() {
        assertEquals("12/1", rational(24, 2).toString());
        assertEquals("-3/4", rational(6, -8).toString());
        assertEquals("0/1", rational(0, 15).toString());
    }

    /**
     * Metodo ausiliario per semplificare la creazione
     * dei numeri razionali nei test.
     */
    private static RationalNumber rational(long numerator,
                                           long denominator) {
        return new RationalNumber(
                BigInteger.valueOf(numerator),
                BigInteger.valueOf(denominator)
        );
    }
}
