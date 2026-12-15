package it.unifi.tesi.cinotti.harness.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record JudgePresentation(TrialId trialId, List<Entry> entries) {

    public JudgePresentation {
        Objects.requireNonNull(trialId, "Trial ID must not be null");
        Objects.requireNonNull(entries, "Presentation entries must not be null");

        entries = List.copyOf(entries);

        if (entries.isEmpty() || entries.size() > CandidateId.CANDIDATES_PER_TRIAL) {
            throw new IllegalArgumentException(
                    "Presentation must contain between 1 and "
                            + CandidateId.CANDIDATES_PER_TRIAL + " candidates"
            );
        }

        Set<String> neutralIds = new HashSet<>();
        Set<CandidateId> candidateIds = new HashSet<>();

        for (Entry entry : entries) {
            if (!trialId.equals(entry.candidateId().trialId())) {
                throw new IllegalArgumentException("Candidate must belong to the presentation trial");
            }

            if (!neutralIds.add(entry.neutralId())) {
                throw new IllegalArgumentException("Duplicate neutral ID: " + entry.neutralId());
            }

            if (!candidateIds.add(entry.candidateId())) {
                throw new IllegalArgumentException("Duplicate candidate ID: " + entry.candidateId());
            }
        }
    }

    public record Entry(String neutralId, CandidateId candidateId) {

        public Entry {
            Objects.requireNonNull(neutralId, "Neutral ID must not be null");
            Objects.requireNonNull(candidateId, "Candidate ID must not be null");

            if (neutralId.isBlank()) {
                throw new IllegalArgumentException("Neutral ID must not be blank");
            }
        }
    }
}