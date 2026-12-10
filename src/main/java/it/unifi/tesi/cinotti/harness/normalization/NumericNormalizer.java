
package it.unifi.tesi.cinotti.harness.normalization;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Normalizza rappresentazioni numeriche testuali secondo una grammatica esplicitamente definita.
 *  Ogni rappresentazione valida viene convertita in un numero razionale canonico, senza perdita di precisione.*/
public final class NumericNormalizer {

    /** Numeri interi con segno opzionale.*/
    private static final Pattern INTEGER_PATTERN =
            Pattern.compile("[+-]?[0-9]+");

    /** Numeri decimali finiti con segno opzionale.*/
    private static final Pattern DECIMAL_PATTERN =
            Pattern.compile(
                    "[+-]?(?:[0-9]+\\.[0-9]+|\\.[0-9]+)"
            );

    /**
     * Frazioni semplici con numeratore e denominatore
     * interi e segni opzionali.
     *
     * Sono ammessi spazi e tabulazioni intorno
     * alla barra di frazione.
     */
    private static final Pattern FRACTION_PATTERN =
            Pattern.compile(
                    "([+-]?[0-9]+)[ \\t]*/[ \\t]*([+-]?[0-9]+)"
            );

    /**
     * Numeri interi o decimali con separatori
     * delle migliaia secondo la convenzione anglosassone.
     */
    private static final Pattern GROUPED_NUMBER_PATTERN =
            Pattern.compile(
                    "[+-]?[1-9][0-9]{0,2}(?:,[0-9]{3})+"
                            + "(?:\\.[0-9]+)?"
            );

    private NumericNormalizer() {
        // Impedisce l'istanziazione della classe.
    }

    /**
     * Normalizza una rappresentazione numerica testuale.
     *
     * @param input rappresentazione numerica originale
     * @return esito della normalizzazione
     */
    public static NormalizationResult normalize(String input) {

        if (input == null) {
            return new NormalizationResult.Failure(
                    NormalizationError.NULL_INPUT
            );
        }

        String value = input.strip();

        if (value.isEmpty()) {
            return new NormalizationResult.Failure(
                    NormalizationError.EMPTY_INPUT
            );
        }

        // Riconoscimento dei numeri interi.
        if (INTEGER_PATTERN.matcher(value).matches()) {
            return normalizeInteger(value);
        }

        // Riconoscimento dei numeri decimali.
        if (DECIMAL_PATTERN.matcher(value).matches()) {
            return normalizeDecimal(value);
        }

        // Riconoscimento delle frazioni semplici.
        Matcher fractionMatcher = FRACTION_PATTERN.matcher(value);

        if (fractionMatcher.matches()) {
            return normalizeFraction(fractionMatcher);
        }

        // Riconoscimento dei separatori delle migliaia.
        if (GROUPED_NUMBER_PATTERN.matcher(value).matches()) {
            String ungroupedValue = value.replace(",", "");

            if (ungroupedValue.contains(".")) {
                return normalizeDecimal(ungroupedValue);
            }

            return normalizeInteger(ungroupedValue);
        }

        // Nessun formato previsto dalla grammatica.
        return new NormalizationResult.Failure(
                NormalizationError.INVALID_FORMAT
        );
    }

    /**
     * Converte un numero intero in un razionale.
     */
    private static NormalizationResult normalizeInteger(
            String value
    ) {
        BigInteger numerator = new BigInteger(value);

        return new NormalizationResult.Success(
                new RationalNumber(numerator, BigInteger.ONE)
        );
    }

    /**
     * Converte un numero decimale finito in un razionale
     * mediante una rappresentazione esatta.
     */
    private static NormalizationResult normalizeDecimal(
            String value
    ) {
        BigDecimal decimal = new BigDecimal(value);

        BigInteger numerator = decimal.unscaledValue();
        BigInteger denominator = BigInteger.TEN.pow(decimal.scale());

        return new NormalizationResult.Success(
                new RationalNumber(numerator, denominator)
        );
    }

    /**
     * Converte una frazione semplice in un razionale,
     * verificando la validità del denominatore.
     */
    private static NormalizationResult normalizeFraction(
            Matcher matcher
    ) {
        BigInteger numerator = new BigInteger(matcher.group(1));
        BigInteger denominator = new BigInteger(matcher.group(2));

        if (denominator.signum() == 0) {
            return new NormalizationResult.Failure(
                    NormalizationError.ZERO_DENOMINATOR
            );
        }

        return new NormalizationResult.Success(
                new RationalNumber(numerator, denominator)
        );
    }
}
