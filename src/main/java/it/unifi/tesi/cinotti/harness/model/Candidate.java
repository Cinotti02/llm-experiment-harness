package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record Candidate(CandidateId id, CandidateOutcome outcome) {

    public Candidate {
        Objects.requireNonNull(id, "Candidate ID must not be null");
        Objects.requireNonNull(outcome, "Candidate outcome must not be null");
    }
}