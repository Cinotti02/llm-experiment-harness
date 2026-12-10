
package it.unifi.tesi.cinotti.harness.normalization;

import java.util.Objects;

/** Rappresenta l'esito di un tentativo di normalizzazione numerica.
 *  L'esito può essere esclusivamente un successo,
 *  contenente un numero razionale valido, oppure
 *  un fallimento, contenente la causa del rifiuto. */
public sealed interface NormalizationResult
        permits NormalizationResult.Success,
        NormalizationResult.Failure {

    /** Rappresenta una normalizzazione completata con successo.
     *  @param value valore razionale normalizzato */
    record Success(RationalNumber value)
            implements NormalizationResult {

        public Success {
            Objects.requireNonNull(
                    value,
                    "Normalized value must not be null"
            );
        }
    }

    /** Rappresenta una normalizzazione fallita.
     *  @param error causa del fallimento */
    record Failure(NormalizationError error)
            implements NormalizationResult {

        public Failure {
            Objects.requireNonNull(
                    error,
                    "Normalization error must not be null"
            );
        }
    }

    /** Verifica se la normalizzazione è riuscita.
     *  @return true in caso di successo */
    default boolean isSuccess() {
        return this instanceof Success;
    }

    /** Verifica se la normalizzazione è fallita.
     *  @return true in caso di fallimento */
    default boolean isFailure() {
        return this instanceof Failure;
    }
}
