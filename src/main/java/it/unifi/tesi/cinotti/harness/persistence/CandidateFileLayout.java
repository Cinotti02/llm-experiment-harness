package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

public record CandidateFileLayout(Path runDirectory, String runId) {

    public CandidateFileLayout {
        Objects.requireNonNull(runDirectory, "Run directory must not be null");
        Objects.requireNonNull(runId, "Run ID must not be null");

        if (runId.isBlank()) {
            throw new IllegalArgumentException("Run ID must not be blank");
        }

        runDirectory = runDirectory.toAbsolutePath().normalize();
    }

    public Path candidateFile(CandidateId candidateId) {
        Objects.requireNonNull(candidateId, "Candidate ID must not be null");

        TrialId trialId = candidateId.trialId();

        if (!runId.equals(trialId.runId())) {
            throw new IllegalArgumentException("Candidate must belong to run " + runId);
        }

        ProblemId problemId = trialId.problemId();

        return runDirectory.resolve("trials")
                .resolve(problemId.split().name().toLowerCase(Locale.ROOT))
                .resolve(Integer.toString(problemId.sourceIndex()))
                .resolve(Integer.toString(trialId.repetitionNumber()))
                .resolve("candidate-" + candidateId.generationPosition() + ".json");
    }
}
