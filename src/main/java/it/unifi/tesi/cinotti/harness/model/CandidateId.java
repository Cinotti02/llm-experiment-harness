package it.unifi.tesi.cinotti.harness.model;

import java.util.Objects;

public record CandidateId(TrialId trialId, int generationPosition) {

    public static final int CANDIDATES_PER_TRIAL = 5;

    private static final int FIRST_GENERATION_POSITION = 1;

    public CandidateId {
        Objects.requireNonNull(trialId, "Trial ID must not be null");

        if (generationPosition < FIRST_GENERATION_POSITION
                || generationPosition > CANDIDATES_PER_TRIAL) {
            throw new IllegalArgumentException(
                    "Generation position must be between "
                            + FIRST_GENERATION_POSITION + " and " + CANDIDATES_PER_TRIAL
            );
        }
    }
}