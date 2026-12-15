package it.unifi.tesi.cinotti.harness.validation;

import it.unifi.tesi.cinotti.harness.model.CandidateId;

import java.util.Objects;

public record ValidatedJudgeOutput(CandidateId candidateId, String justification) {

    public ValidatedJudgeOutput {
        Objects.requireNonNull(candidateId, "Candidate ID must not be null");
        Objects.requireNonNull(justification, "Justification must not be null");

        if (justification.isBlank()) {
            throw new IllegalArgumentException("Justification must not be blank");
        }
    }
}
