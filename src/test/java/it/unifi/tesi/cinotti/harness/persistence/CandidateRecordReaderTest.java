package it.unifi.tesi.cinotti.harness.persistence;

import it.unifi.tesi.cinotti.harness.model.CandidateId;
import it.unifi.tesi.cinotti.harness.model.DatasetSplit;
import it.unifi.tesi.cinotti.harness.model.ProblemId;
import it.unifi.tesi.cinotti.harness.model.TrialId;
import it.unifi.tesi.cinotti.harness.validation.OutputValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidateRecordReaderTest {

    private static final String RUN_ID = "pilot-01";
    private static final TrialId TRIAL_ID =
            new TrialId(RUN_ID, new ProblemId(DatasetSplit.TRAIN, 0), 1);
    private static final CandidateId CANDIDATE_ID = new CandidateId(TRIAL_ID, 3);

    @TempDir
    Path runDirectory;

    private CandidateFileLayout layout;
    private CandidateRecordReader reader;

    @BeforeEach
    void createReader() {
        layout = new CandidateFileLayout(runDirectory, RUN_ID);
        reader = new CandidateRecordReader(layout);
    }

    @Test
    void shouldReturnEmptyWhenTheCandidateFileIsAbsent() throws IOException {
        assertEquals(Optional.empty(), reader.read(CANDIDATE_ID));
    }

    @Test
    void shouldRecoverTheRawOutputAndSpecificRejectionAfterReopening() throws IOException {
        String rawOutput = " \t{\"answer\":\"12 kg\",\"explanation\":\"Text\"}\r\n";
        String json = CandidateRecordSerializer.serialize(
                CANDIDATE_ID, OutputValidator.validateSolver(rawOutput)
        );
        new CandidateFileStore(layout).save(CANDIDATE_ID, json);

        CandidateFileLayout reopenedLayout = new CandidateFileLayout(runDirectory, RUN_ID);
        ObjectNode record = new CandidateRecordReader(reopenedLayout).read(CANDIDATE_ID).orElseThrow();

        assertEquals(rawOutput, record.path("raw_output").stringValue());
        assertEquals("invalid_output", record.path("status").stringValue());
        assertEquals("INVALID_FORMAT", record.path("error").path("normalization_code").stringValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "[]", "{}", "{\"run_id\":", "{} {}", "{\"key\":1,\"key\":2}"})
    void shouldReportCorruptFilesWithTheirPath(String json) throws IOException {
        Path candidateFile = writeCandidateFile(json);

        IOException failure = assertThrows(IOException.class, () -> reader.read(CANDIDATE_ID));

        assertTrue(failure.getMessage().contains(candidateFile.toString()));
    }

    @Test
    void shouldRejectARecordSavedUnderTheWrongCandidatePath() throws IOException {
        CandidateId otherCandidate = new CandidateId(TRIAL_ID, 4);
        String json = CandidateRecordSerializer.serialize(
                otherCandidate, OutputValidator.validateSolver(null)
        );
        writeCandidateFile(json);

        assertThrows(IOException.class, () -> reader.read(CANDIDATE_ID));
    }

    @Test
    void shouldRejectAnIncompleteOutcomeEvenWhenTheIdentityMatches() throws IOException {
        String completeRecord = CandidateRecordSerializer.serialize(
                CANDIDATE_ID, OutputValidator.validateSolver(null)
        );
        int errorFieldStart = completeRecord.indexOf(",\"error\":");
        String incompleteRecord = completeRecord.substring(0, errorFieldStart) + "}";
        writeCandidateFile(incompleteRecord);

        assertThrows(IOException.class, () -> reader.read(CANDIDATE_ID));
    }

    private Path writeCandidateFile(String json) throws IOException {
        Path candidateFile = layout.candidateFile(CANDIDATE_ID);
        Files.createDirectories(candidateFile.getParent());
        return Files.writeString(candidateFile, json, UTF_8);
    }
}
