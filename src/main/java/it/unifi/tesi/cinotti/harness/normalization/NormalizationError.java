
package it.unifi.tesi.cinotti.harness.normalization;

/** Cause di fallimento della normalizzazione*/
public enum NormalizationError {

    /** La stringa fornita è null.*/
    NULL_INPUT,

    /** La stringa è vuota o contiene esclusivamente spazi.*/
    EMPTY_INPUT,

    /** La stringa non rispetta la grammatica numerica prevista dal normalizzatore.*/
    INVALID_FORMAT,

    /** La frazione presenta un denominatore uguale a zero.*/
    ZERO_DENOMINATOR
}
