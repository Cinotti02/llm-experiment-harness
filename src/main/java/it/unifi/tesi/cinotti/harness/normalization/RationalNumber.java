
package it.unifi.tesi.cinotti.harness.normalization;

import java.math.BigInteger;
import java.util.Objects;

/**
 * Rappresenta un numero razionale in forma canonica.
 *
 * Il numeratore e il denominatore sono interi a precisione
 * arbitraria. La frazione è sempre ridotta ai minimi termini
 * e il denominatore è strettamente positivo.
 *
 * Lo zero è rappresentato unicamente come 0/1.
 *
 * @param numerator numeratore
 * @param denominator denominatore
 */
public record RationalNumber(
        BigInteger numerator,
        BigInteger denominator
) {

    public RationalNumber {

        Objects.requireNonNull(numerator, "Numerator must not be null");
        Objects.requireNonNull(denominator, "Denominator must not be null");

        // Il denominatore non può essere nullo.
        if (denominator.signum() == 0) {
            throw new IllegalArgumentException(
                    "Denominator must not be zero"
            );
        }

        // Il segno viene trasferito al numeratore.
        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }

        // Riduzione della frazione ai minimi termini.
        BigInteger gcd = numerator.gcd(denominator);

        numerator = numerator.divide(gcd);
        denominator = denominator.divide(gcd);
    }

    @Override
    public String toString() {
        return numerator + "/" + denominator;
    }
}