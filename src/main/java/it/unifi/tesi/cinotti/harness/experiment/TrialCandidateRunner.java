package it.unifi.tesi.cinotti.harness.experiment;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.persistence.CandidateFileLayout;
import it.unifi.tesi.cinotti.harness.persistence.CandidateFileStore;
import it.unifi.tesi.cinotti.harness.persistence.CandidateRecordReader;
import it.unifi.tesi.cinotti.harness.persistence.CandidateRecordSerializer;
import it.unifi.tesi.cinotti.harness.validation.OutputValidator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class TrialCandidateRunner {

    private static final int FIRST_GENERATION_POSITION = 1;

    private final CandidateRecordReader reader;
    private final CandidateFileStore store;

    public TrialCandidateRunner(CandidateFileLayout layout) {
        this.reader = new CandidateRecordReader(layout);
        this.store = new CandidateFileStore(layout);
    }

    /**
     * Completa le posizioni mancanti fino alla posizione indicata, inclusa.
     * I record salvati nel segmento vengono letti prima di avviare la generazione.
     */
    public void generateThrough(
            TrialId trialId,
            int lastGenerationPosition,
            Function<CandidateId, String> generateOutput
    ) throws IOException {
        Objects.requireNonNull(trialId, "Trial ID must not be null");
        Objects.requireNonNull(generateOutput, "Output generator must not be null");

        if (lastGenerationPosition < FIRST_GENERATION_POSITION
                || lastGenerationPosition > CandidateId.CANDIDATES_PER_TRIAL) {
            throw new IllegalArgumentException("Last generation position must belong to the pool");
        }

        List<CandidateId> missingCandidates = new ArrayList<>();

        for (int position = FIRST_GENERATION_POSITION; position <= lastGenerationPosition; position++) {
            CandidateId candidateId = new CandidateId(trialId, position);

            if (reader.read(candidateId).isEmpty()) {
                missingCandidates.add(candidateId);
            }
        }

        for (CandidateId candidateId : missingCandidates) {
            String rawOutput = generateOutput.apply(candidateId);
            String json = CandidateRecordSerializer.serialize(
                    candidateId, OutputValidator.validateSolver(rawOutput)
            );

            store.save(candidateId, json);
        }
    }
}
