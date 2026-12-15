package it.unifi.tesi.cinotti.harness.model;

import it.unifi.tesi.cinotti.harness.normalization.RationalNumber;

import java.util.Objects;

public sealed interface CandidateOutcome
        permits CandidateOutcome.Valid,
        CandidateOutcome.InvalidOutput,
        CandidateOutcome.TechnicalFailure {

    record Valid(String rawOutput, RationalNumber answer, String explanation)
            implements CandidateOutcome {

        public Valid {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(answer, "Answer must not be null");
            Objects.requireNonNull(explanation, "Explanation must not be null");

            if (rawOutput.isBlank()) {
                throw new IllegalArgumentException("Raw output must not be blank");
            }

            if (explanation.isBlank()) {
                throw new IllegalArgumentException("Explanation must not be blank");
            }
        }
    }

    record InvalidOutput(String rawOutput, ValidationStage stage)
            implements CandidateOutcome {

        public InvalidOutput {
            Objects.requireNonNull(rawOutput, "Raw output must not be null");
            Objects.requireNonNull(stage, "Validation stage must not be null");
        }
    }

    record TechnicalFailure(String reason) implements CandidateOutcome {

        public TechnicalFailure {
            Objects.requireNonNull(reason, "Failure reason must not be null");

            if (reason.isBlank()) {
                throw new IllegalArgumentException("Failure reason must not be blank");
            }
        }
    }

    enum ValidationStage {
        PARSING,
        STRUCTURE,
        CONTENT
    }
}