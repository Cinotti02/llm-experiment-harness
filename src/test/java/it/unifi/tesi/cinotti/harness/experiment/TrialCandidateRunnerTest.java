package it.unifi.tesi.cinotti.harness.experiment;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.persistence.CandidateFileLayout;
import it.unifi.tesi.cinotti.harness.persistence.CandidateRecordReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrialCandidateRunnerTest {

    private static final String RUN_ID = "pilot-01";
    private static final TrialId TRIAL_ID =
            new TrialId(RUN_ID, new ProblemId(DatasetSplit.TRAIN, 0), 1);
    private static final CandidateId THIRD_CANDIDATE = new CandidateId(TRIAL_ID, 3);
    private static final int STOP_AFTER = 3;
    private static final List<String> SIMULATED_ANSWERS = List.of("12", "24/2", "12 kg", "12.0", "15");

    @TempDir
    Path runDirectory;

    @Test
    void shouldResumeAfterTheThirdCandidateWithoutRegeneratingAnInvalidOutput() throws IOException {
        CandidateFileLayout initialLayout = new CandidateFileLayout(runDirectory, RUN_ID);
        List<Integer> firstPass = new ArrayList<>();

        new TrialCandidateRunner(initialLayout).generateThrough(TRIAL_ID, STOP_AFTER, candidateId -> {
            firstPass.add(candidateId.generationPosition());
            return simulatedOutput(candidateId.generationPosition());
        });

        assertEquals(List.of(1, 2, 3), firstPass);
        assertEquals(3L, countFiles(initialLayout));

        CandidateFileLayout reopenedLayout = new CandidateFileLayout(runDirectory, RUN_ID);
        CandidateRecordReader reader = new CandidateRecordReader(reopenedLayout);
        ObjectNode thirdBeforeResume = reader.read(THIRD_CANDIDATE).orElseThrow();
        assertEquals("invalid_output", thirdBeforeResume.path("status").stringValue());
        assertEquals(simulatedOutput(STOP_AFTER), thirdBeforeResume.path("raw_output").stringValue());
        assertEquals("INVALID_FORMAT", thirdBeforeResume.path("error").path("normalization_code").stringValue());
        assertTrue(reader.read(new CandidateId(TRIAL_ID, 4)).isEmpty());
        assertTrue(reader.read(new CandidateId(TRIAL_ID, 5)).isEmpty());

        List<Integer> secondPass = new ArrayList<>();
        TrialCandidateRunner reopenedRunner = new TrialCandidateRunner(reopenedLayout);
        reopenedRunner.generateThrough(TRIAL_ID, CandidateId.CANDIDATES_PER_TRIAL, candidateId -> {
            secondPass.add(candidateId.generationPosition());
            return simulatedOutput(candidateId.generationPosition());
        });

        assertEquals(List.of(4, 5), secondPass);
        assertEquals(thirdBeforeResume, reader.read(THIRD_CANDIDATE).orElseThrow());
        assertEquals(5L, countFiles(reopenedLayout));
        assertEquals("12/1", reader.read(new CandidateId(TRIAL_ID, 4)).orElseThrow().path("answer").stringValue());
        assertEquals("15/1", reader.read(new CandidateId(TRIAL_ID, 5)).orElseThrow().path("answer").stringValue());

        reopenedRunner.generateThrough(TRIAL_ID, CandidateId.CANDIDATES_PER_TRIAL, candidateId -> {
            throw new AssertionError("A completed trial must not generate another candidate: " + candidateId);
        });
    }

    @Test
    void shouldReportCorruptionBeforeGeneratingAnyMissingCandidate() throws IOException {
        CandidateFileLayout layout = new CandidateFileLayout(runDirectory, RUN_ID);
        Path candidateFile = layout.candidateFile(THIRD_CANDIDATE);
        Files.createDirectories(candidateFile.getParent());
        Files.writeString(candidateFile, "{\"status\":");

        assertThrows(IOException.class,
                () -> new TrialCandidateRunner(layout).generateThrough(TRIAL_ID, STOP_AFTER, candidateId -> {
                    throw new AssertionError("Corruption must stop generation: " + candidateId);
                }));

        assertEquals(1L, countFiles(layout));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void shouldRejectLimitsOutsideThePool(int lastPosition) {
        TrialCandidateRunner runner = new TrialCandidateRunner(new CandidateFileLayout(runDirectory, RUN_ID));

        assertThrows(IllegalArgumentException.class,
                () -> runner.generateThrough(TRIAL_ID, lastPosition, candidateId -> {
                    throw new AssertionError("An invalid limit must not generate any candidate");
                }));
    }

    private static String simulatedOutput(int position) {
        String answer = SIMULATED_ANSWERS.get(position - 1);
        return "{\"answer\":\"" + answer + "\",\"explanation\":\"Simulated response.\"}";
    }

    private static long countFiles(CandidateFileLayout layout) throws IOException {
        try (Stream<Path> files = Files.list(layout.candidateFile(THIRD_CANDIDATE).getParent())) {
            return files.count();
        }
    }
}
