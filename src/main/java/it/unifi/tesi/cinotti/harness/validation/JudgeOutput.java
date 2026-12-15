package it.unifi.tesi.cinotti.harness.validation;

import java.util.Objects;

public record JudgeOutput(String selectedId, String justification) {

    public JudgeOutput {
        Objects.requireNonNull(selectedId, "Selected ID must not be null");
        Objects.requireNonNull(justification, "Justification must not be null");
    }
}