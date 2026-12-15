package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CandidateFileLayoutTest {

    private static final String RUN_ID = "pilot-01";
    private static final Path RUN_DIRECTORY = Path.of("runs", "pilot-01");
    private static final ProblemId TRAIN_PROBLEM = new ProblemId(DatasetSplit.TRAIN, 0);
    private static final TrialId TRIAL_ID = new TrialId(RUN_ID, TRAIN_PROBLEM, 1);
    private static final CandidateId CANDIDATE_ID = new CandidateId(TRIAL_ID, 3);

    @Test
    void shouldResolveTheSameFileWhenTheRunIsReopened() {
        CandidateFileLayout firstLayout = new CandidateFileLayout(RUN_DIRECTORY, RUN_ID);
        CandidateFileLayout reopenedLayout =
                new CandidateFileLayout(RUN_DIRECTORY.resolve("."), RUN_ID);
        Path expectedFile = RUN_DIRECTORY.toAbsolutePath().normalize()
                .resolve(Path.of("trials", "train", "0", "1", "candidate-3.json"));

        assertEquals(expectedFile, firstLayout.candidateFile(CANDIDATE_ID));
        assertEquals(expectedFile, reopenedLayout.candidateFile(CANDIDATE_ID));
    }

    @Test
    void shouldDistinguishSplitProblemRepetitionAndGenerationPosition() {
        CandidateFileLayout layout = new CandidateFileLayout(RUN_DIRECTORY, RUN_ID);
        Path expectedFile = layout.candidateFile(CANDIDATE_ID);
        TrialId testTrial = new TrialId(RUN_ID, new ProblemId(DatasetSplit.TEST, 0), 1);
        TrialId otherProblem = new TrialId(RUN_ID, new ProblemId(DatasetSplit.TRAIN, 1), 1);
        TrialId repeatedTrial = new TrialId(RUN_ID, TRAIN_PROBLEM, 2);

        assertNotEquals(expectedFile, layout.candidateFile(new CandidateId(testTrial, 3)));
        assertNotEquals(expectedFile, layout.candidateFile(new CandidateId(otherProblem, 3)));
        assertNotEquals(expectedFile, layout.candidateFile(new CandidateId(repeatedTrial, 3)));
        assertNotEquals(expectedFile, layout.candidateFile(new CandidateId(TRIAL_ID, 4)));
    }

    @Test
    void shouldRejectACandidateFromAnotherRun() {
        CandidateFileLayout layout = new CandidateFileLayout(RUN_DIRECTORY, RUN_ID);
        TrialId otherRun = new TrialId("pilot-02", TRAIN_PROBLEM, 1);

        assertThrows(IllegalArgumentException.class,
                () -> layout.candidateFile(new CandidateId(otherRun, 3)));
    }

    @Test
    void shouldUseTheSuppliedDirectoryWhenTheRunIdContainsPathCharacters() {
        String runId = "../run/label";
        CandidateFileLayout layout = new CandidateFileLayout(RUN_DIRECTORY, runId);
        CandidateId candidate = new CandidateId(new TrialId(runId, TRAIN_PROBLEM, 1), 3);

        assertEquals(new CandidateFileLayout(RUN_DIRECTORY, RUN_ID).candidateFile(CANDIDATE_ID),
                layout.candidateFile(candidate));
    }

    @Test
    void shouldRejectNullDirectoryOrCandidateId() {
        CandidateFileLayout layout = new CandidateFileLayout(RUN_DIRECTORY, RUN_ID);

        assertThrows(NullPointerException.class, () -> new CandidateFileLayout(null, RUN_ID));
        assertThrows(NullPointerException.class, () -> layout.candidateFile(null));
    }

    @Test
    void shouldRejectNullRunId() {
        assertThrows(NullPointerException.class, () -> new CandidateFileLayout(RUN_DIRECTORY, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t"})
    void shouldRejectBlankRunId(String runId) {
        assertThrows(IllegalArgumentException.class, () -> new CandidateFileLayout(RUN_DIRECTORY, runId));
    }
}
