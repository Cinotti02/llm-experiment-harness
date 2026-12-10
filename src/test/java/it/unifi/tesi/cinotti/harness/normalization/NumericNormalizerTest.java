
package it.unifi.tesi.cinotti.harness.normalization;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica il rispetto della grammatica numerica
 * e la correttezza della normalizzazione.
 */
class NumericNormalizerTest {

    /**
     * Verifica la conversione esatta delle rappresentazioni
     * numeriche ammesse dalla grammatica.
     */
    @ParameterizedTest
    @MethodSource("validInputs")
    void shouldNormalizeValidInput(
            String input,
            String expectedNumerator,
            String expectedDenominator
    ) {
        NormalizationResult result =
                NumericNormalizer.normalize(input);

        NormalizationResult.Success success = assertInstanceOf(
                NormalizationResult.Success.class,
                result
        );

        assertEquals(
                new BigInteger(expectedNumerator),
                success.value().numerator()
        );

        assertEquals(
                new BigInteger(expectedDenominator),
                success.value().denominator()
        );

        assertTrue(result.isSuccess());
        assertFalse(result.isFailure());
    }

    /**
     * Fornisce rappresentazioni valide e relativi
     * numeratori e denominatori attesi.
     */
    private static Stream<Arguments> validInputs() {
        return Stream.of(

                // Numeri interi.
                Arguments.of("12", "12", "1"),
                Arguments.of("+12", "12", "1"),
                Arguments.of("-12", "-12", "1"),
                Arguments.of("0012", "12", "1"),
                Arguments.of("0", "0", "1"),
                Arguments.of("-0", "0", "1"),

                // Numeri decimali finiti.
                Arguments.of("12.0", "12", "1"),
                Arguments.of("0.75", "3", "4"),
                Arguments.of(".5", "1", "2"),
                Arguments.of("-.5", "-1", "2"),
                Arguments.of("+.5", "1", "2"),
                Arguments.of("-0.125", "-1", "8"),
                Arguments.of("12.375", "99", "8"),
                Arguments.of("0.000", "0", "1"),
                Arguments.of("-0.00", "0", "1"),
                Arguments.of("1.2300", "123", "100"),

                // Frazioni semplici.
                Arguments.of("24/2", "12", "1"),
                Arguments.of("-6/8", "-3", "4"),
                Arguments.of("6/-8", "-3", "4"),
                Arguments.of("-6/-8", "3", "4"),
                Arguments.of("+6/+8", "3", "4"),
                Arguments.of("0/5", "0", "1"),
                Arguments.of("0/-5", "0", "1"),
                Arguments.of("2/3", "2", "3"),

                // Separatori delle migliaia.
                Arguments.of("1,000", "1000", "1"),
                Arguments.of("12,345", "12345", "1"),
                Arguments.of("1,234,567", "1234567", "1"),
                Arguments.of("1,234.50", "2469", "2"),
                Arguments.of("-1,000.25", "-4001", "4"),
                Arguments.of("+1,000", "1000", "1"),

                // Spazi esterni e intorno alla frazione.
                Arguments.of(" 12 ", "12", "1"),
                Arguments.of("\t12\n", "12", "1"),
                Arguments.of("12 / 2", "6", "1"),
                Arguments.of("12\t/\t2", "6", "1"),

                // Numeri a precisione arbitraria.
                Arguments.of(
                        "123456789012345678901234567890",
                        "123456789012345678901234567890",
                        "1"
                ),
                Arguments.of(
                        "0.00000000000000000001",
                        "1",
                        "100000000000000000000"
                )
        );
    }

    /**
     * Verifica il rifiuto delle rappresentazioni
     * non previste dalla grammatica.
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "12 kg",
            "$12",
            "12%",
            "2+3",
            "12 or 13",
            "1,2",
            "1.234,56",
            "1e3",
            "1 1/2",
            "1.5/2",
            "1,000/2",
            "NaN",
            "Infinity",
            "-Infinity",
            "12.",
            "\u221212",
            "1 000",
            "abc",
            "Answer: 12",
            "12/2/3",
            "12//2",
            "12,34",
            "1234,567",
            "01,000",
            "1,,000",
            "1,000.",
            "1.2.3",
            "--12",
            "+-12",
            "12 13",
            "12\n13",
            "12\n/\n2",
            "1_000",
            ".",
            "+",
            "-"
    })
    void shouldRejectInvalidFormat(String input) {

        assertFailure(
                input,
                NormalizationError.INVALID_FORMAT
        );
    }

    /**
     * Verifica la gestione degli input assenti o vuoti.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "   ",
            "\t",
            "\n",
            " \t\n "
    })
    void shouldRejectMissingOrEmptyInput(String input) {

        NormalizationError expectedError = input == null
                ? NormalizationError.NULL_INPUT
                : NormalizationError.EMPTY_INPUT;

        assertFailure(input, expectedError);
    }

    /**
     * Verifica il rifiuto delle frazioni con
     * denominatore uguale a zero.
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "5/0",
            "0/0",
            "5/-0",
            "5/+0",
            "5/000",
            "5 / 0"
    })
    void shouldRejectZeroDenominator(String input) {

        assertFailure(
                input,
                NormalizationError.ZERO_DENOMINATOR
        );
    }

    /**
     * Verifica che rappresentazioni matematicamente
     * equivalenti producano lo stesso risultato.
     */
    @Test
    void shouldNormalizeEquivalentRepresentationsEqually() {

        NormalizationResult integer =
                NumericNormalizer.normalize("12");

        NormalizationResult decimal =
                NumericNormalizer.normalize("12.0");

        NormalizationResult fraction =
                NumericNormalizer.normalize("24/2");

        assertInstanceOf(
                NormalizationResult.Success.class,
                integer
        );

        assertEquals(integer, decimal);
        assertEquals(integer, fraction);
    }

    /**
     * Verifica il determinismo della normalizzazione.
     */
    @Test
    void shouldProduceDeterministicResults() {

        String input = "1,234.50";

        NormalizationResult first =
                NumericNormalizer.normalize(input);

        assertInstanceOf(
                NormalizationResult.Success.class,
                first
        );

        for (int i = 0; i < 10; i++) {
            assertEquals(
                    first,
                    NumericNormalizer.normalize(input)
            );
        }
    }

    /**
     * Verifica che un fallimento contenga
     * esattamente la categoria di errore attesa.
     */
    private static void assertFailure(
            String input,
            NormalizationError expectedError
    ) {
        NormalizationResult result =
                NumericNormalizer.normalize(input);

        NormalizationResult.Failure failure = assertInstanceOf(
                NormalizationResult.Failure.class,
                result
        );

        assertEquals(expectedError, failure.error());
        assertFalse(result.isSuccess());
        assertTrue(result.isFailure());
    }
}
